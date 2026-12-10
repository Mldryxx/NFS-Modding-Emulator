package id.nfsmodding.emulator

import android.content.ContentResolver
import android.net.Uri
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream

data class RuntimePackageInfo(
    val id: String,
    val version: String,
    val hostAbi: String,
    val guestArchitectures: List<String>,
    val wineLauncher: String,
    val box64Launcher: String?,
    val box86Launcher: String?,
    val rootfs: String,
    val entryCount: Int
) {
    fun summary(): String = buildString {
        appendLine("$id • $version")
        appendLine("Host: $hostAbi")
        appendLine("Guest: ${guestArchitectures.joinToString()}")
        appendLine("Wine: $wineLauncher")
        appendLine("Box64: ${box64Launcher ?: "tidak disertakan"}")
        appendLine("Box86: ${box86Launcher ?: "tidak disertakan"}")
        append("File dalam paket: $entryCount")
    }
}

object RuntimePackageInspector {
    private const val MANIFEST = "nfs-runtime.json"
    private const val MAX_MANIFEST_BYTES = 128 * 1024
    private const val MAX_ENTRIES = 100_000
    private const val MAX_EXPANDED_BYTES = 4L * 1024L * 1024L * 1024L

    fun inspect(resolver: ContentResolver, uri: Uri): RuntimePackageInfo {
        val names = HashSet<String>()
        var manifestText: String? = null
        var totalBytes = 0L
        var entryCount = 0

        val input = resolver.openInputStream(uri)
            ?: throw IllegalArgumentException("File runtime tidak dapat dibuka.")

        ZipInputStream(input).use { zip ->
            val buffer = ByteArray(32 * 1024)
            while (true) {
                val entry = zip.nextEntry ?: break
                entryCount++
                require(entryCount <= MAX_ENTRIES) { "Jumlah file dalam paket terlalu banyak." }

                val name = entry.name
                val checkedName = if (entry.isDirectory) name.removeSuffix("/") else name
                require(isSafeRelativePath(checkedName)) { "Paket berisi path tidak aman: $name" }
                if (!entry.isDirectory) names.add(name)

                val capture = name == MANIFEST && !entry.isDirectory
                val manifestBuffer = if (capture) ByteArrayOutputStream() else null
                var entryBytes = 0L

                while (true) {
                    val read = zip.read(buffer)
                    if (read < 0) break
                    entryBytes += read
                    totalBytes += read
                    require(totalBytes <= MAX_EXPANDED_BYTES) {
                        "Ukuran hasil ekstraksi paket melewati batas pemeriksaan 4 GiB."
                    }
                    if (manifestBuffer != null) {
                        require(entryBytes <= MAX_MANIFEST_BYTES) { "Manifest runtime terlalu besar." }
                        manifestBuffer.write(buffer, 0, read)
                    }
                }

                if (capture) {
                    require(manifestText == null) { "Manifest runtime ditemukan lebih dari satu." }
                    manifestText = manifestBuffer!!.toString(Charsets.UTF_8.name())
                }
                zip.closeEntry()
            }
        }

        val rawManifest = manifestText ?: throw IllegalArgumentException(
            "Manifest $MANIFEST tidak ditemukan di dalam ZIP."
        )
        val json = JSONObject(rawManifest)
        require(json.optInt("schemaVersion", -1) == 1) { "Versi skema runtime tidak didukung." }

        val id = json.getString("id")
        val version = json.getString("version")
        val hostAbi = json.getString("hostAbi")
        require(hostAbi == "arm64-v8a") { "Runtime ini bukan paket ARM64 (arm64-v8a)." }

        val guestArray = json.getJSONArray("guestArchitectures")
        val guests = (0 until guestArray.length()).map { guestArray.getString(it) }
        require(guests.isNotEmpty() && guests.all { it == "x86" || it == "x86_64" }) {
            "Arsitektur aplikasi Windows di paket tidak valid."
        }

        val rootfs = normalizeManifestPath(json.getString("rootfs"))
        val wine = normalizeManifestPath(json.getString("wineLauncher"))
        val box64 = json.optString("box64Launcher").takeIf { it.isNotBlank() }
            ?.let(::normalizeManifestPath)
        val box86 = json.optString("box86Launcher").takeIf { it.isNotBlank() }
            ?.let(::normalizeManifestPath)

        require(names.contains(wine)) { "Executable Wine tidak ditemukan: $wine" }
        require(names.any { it.startsWith("$rootfs/") }) { "Direktori rootfs tidak ditemukan." }
        if ("x86_64" in guests) {
            require(box64 != null && names.contains(box64)) { "Executable Box64 tidak ditemukan." }
        }
        if ("x86" in guests) {
            require(box86 != null && names.contains(box86)) { "Executable Box86 tidak ditemukan." }
        }

        return RuntimePackageInfo(
            id, version, hostAbi, guests, wine, box64, box86, rootfs, entryCount
        )
    }

    internal fun isSafeArchivePath(path: String): Boolean = isSafeRelativePath(path)

    private fun normalizeManifestPath(path: String): String {
        require(isSafeRelativePath(path) && !path.endsWith("/")) { "Path manifest tidak valid: $path" }
        return path
    }

    private fun isSafeRelativePath(path: String): Boolean {
        if (path.isBlank() || path.startsWith("/") || path.startsWith("\\")) return false
        if (path.contains('\\') || path.contains('\u0000') || path.contains(':')) return false
        return path.split('/').none { it == ".." || it == "." || it.isBlank() }
    }
}

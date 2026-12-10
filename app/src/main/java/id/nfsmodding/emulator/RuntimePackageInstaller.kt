package id.nfsmodding.emulator

import android.content.ContentResolver
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.io.FileInputStream
import java.util.zip.ZipInputStream

data class InstalledRuntime(val info: RuntimePackageInfo, val directory: File)

object RuntimePackageInstaller {
    private const val MAX_ENTRIES = 100_000
    private const val MAX_EXPANDED_BYTES = 4L * 1024L * 1024L * 1024L

    fun install(resolver: ContentResolver, uri: Uri, runtimeRoot: File): InstalledRuntime {
        val info = RuntimePackageInspector.inspect(resolver, uri)
        require(info.id.matches(Regex("[A-Za-z0-9._-]{1,80}"))) { "ID runtime tidak aman." }
        require(info.version.matches(Regex("[A-Za-z0-9._+-]{1,40}"))) { "Versi runtime tidak aman." }

        val parent = File(runtimeRoot, info.id)
        val destination = File(parent, info.version)
        if (destination.exists()) {
            require(File(destination, ".nfs-runtime-installed").isFile) {
                "Folder tujuan sudah ada dan bukan instalasi runtime yang dikenali."
            }
            return InstalledRuntime(info, destination)
        }

        require(parent.mkdirs() || parent.isDirectory) { "Folder runtime tidak dapat dibuat." }
        val staging = File(parent, ".${info.version}.staging-${System.nanoTime()}")
        require(staging.mkdir()) { "Folder staging runtime gagal dibuat." }

        try {
            val seen = HashSet<String>()
            var totalBytes = 0L
            var entries = 0
            val input = resolver.openInputStream(uri)
                ?: throw IllegalArgumentException("Paket runtime tidak dapat dibuka.")

            ZipInputStream(input).use { zip ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    val entry = zip.nextEntry ?: break
                    entries++
                    require(entries <= MAX_ENTRIES) { "Jumlah file runtime melewati batas." }

                    val rawName = entry.name
                    val name = if (entry.isDirectory) rawName.removeSuffix("/") else rawName
                    require(RuntimePackageInspector.isSafeArchivePath(name)) {
                        "Path tidak aman di dalam ZIP: $rawName"
                    }
                    require(seen.add(name)) { "Path duplikat di dalam ZIP: $name" }

                    val output = File(staging, name)
                    val canonicalRoot = staging.canonicalFile
                    val canonicalOutput = output.canonicalFile
                    require(canonicalOutput.path.startsWith(canonicalRoot.path + File.separator)) {
                        "Path ZIP keluar dari folder instalasi."
                    }

                    if (entry.isDirectory) {
                        require(output.mkdirs() || output.isDirectory) { "Gagal membuat direktori $name." }
                    } else {
                        val directory = output.parentFile
                        require(directory != null && (directory.mkdirs() || directory.isDirectory)) {
                            "Gagal membuat direktori untuk $name."
                        }
                        FileOutputStream(output).use { out ->
                            while (true) {
                                val read = zip.read(buffer)
                                if (read < 0) break
                                totalBytes += read
                                require(totalBytes <= MAX_EXPANDED_BYTES) {
                                    "Ukuran hasil ekstraksi melewati batas 4 GiB."
                                }
                                out.write(buffer, 0, read)
                            }
                            out.fd.sync()
                        }
                    }
                    zip.closeEntry()
                }
            }

            val requiredExecutables = listOfNotNull(
                info.wineLauncher, info.box64Launcher, info.box86Launcher
            )
            requiredExecutables.forEach { relative ->
                val executable = File(staging, relative)
                require(executable.isFile && executable.length() > 0L) {
                    "Executable runtime kosong atau hilang: $relative"
                }
                require(executable.setExecutable(true, true) || executable.canExecute()) {
                    "Tidak dapat menandai executable: $relative"
                }
            }

            info.box64Launcher?.let { verifyArm64Elf(File(staging, it), "Box64") }
            info.box86Launcher?.let { verifyArm64Elf(File(staging, it), "Box86") }
            verifyWineLauncher(File(staging, info.wineLauncher))

            File(staging, ".nfs-runtime-installed").writeText(
                "id=${info.id}\nversion=${info.version}\nabi=${info.hostAbi}\n"
            )

            require(staging.renameTo(destination)) {
                "Instalasi gagal dipindahkan ke folder final."
            }
            return InstalledRuntime(info, destination)
        } catch (error: Exception) {
            staging.deleteRecursively()
            throw error
        }
    }

    private fun verifyArm64Elf(file: File, label: String) {
        val header = ByteArray(20)
        FileInputStream(file).use { input ->
            var offset = 0
            while (offset < header.size) {
                val count = input.read(header, offset, header.size - offset)
                require(count > 0) { "$label bukan executable ELF yang valid." }
                offset += count
            }
        }
        require(
            header[0] == 0x7f.toByte() && header[1] == 'E'.code.toByte() &&
            header[2] == 'L'.code.toByte() && header[3] == 'F'.code.toByte()
        ) { "$label bukan file ELF." }
        require(header[4] == 2.toByte() && header[5] == 1.toByte()) {
            "$label harus ELF 64-bit little-endian."
        }
        val machine = (header[18].toInt() and 0xff) or ((header[19].toInt() and 0xff) shl 8)
        require(machine == 183) { "$label bukan binary ARM64 (EM_AARCH64)." }
    }

    private fun verifyWineLauncher(file: File) {
        val header = ByteArray(4)
        FileInputStream(file).use { input ->
            var offset = 0
            while (offset < header.size) {
                val count = input.read(header, offset, header.size - offset)
                require(count > 0) { "Wine launcher terlalu pendek." }
                offset += count
            }
        }
        val isElf = header[0] == 0x7f.toByte() && header[1] == 'E'.code.toByte() &&
            header[2] == 'L'.code.toByte() && header[3] == 'F'.code.toByte()
        if (isElf) verifyArm64Elf(file, "Wine")
        else {
            val prefix = file.inputStream().bufferedReader().use { it.readLine() ?: "" }
            require(prefix.startsWith("#!")) {
                "Wine launcher harus berupa ELF ARM64 atau skrip dengan shebang."
            }
        }
    }
}

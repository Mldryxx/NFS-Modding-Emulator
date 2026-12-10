package id.nfsmodding.emulator

import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest
import java.util.Locale

data class BinImportResult(
    val file: File,
    val backup: File?,
    val sizeBytes: Long,
    val sha256: String,
    val headerHex: String
)

/** Streaming, byte-preserving workspace. Unknown BIN formats are never rewritten. */
object BinWorkspaceEngine {
    private const val BUFFER_SIZE = 256 * 1024
    private const val MAX_FILE_NAME = 120

    fun safeFileName(displayName: String): String {
        val leaf = displayName.substringAfterLast('/').substringAfterLast('\\')
        val cleaned = leaf.replace(Regex("[^A-Za-z0-9._ -]"), "_")
            .trim().trim('.', ' ').take(MAX_FILE_NAME)
        return cleaned.ifBlank { "nfs_archive.bin" }
    }

    fun importStream(input: InputStream, workspace: File, displayName: String): BinImportResult {
        require(workspace.mkdirs() || workspace.isDirectory) { "Folder workspace tidak dapat dibuat." }
        val name = safeFileName(displayName)
        val destination = File(workspace, name)
        val temp = File(workspace, ".$name.importing")
        val backup = if (destination.isFile) {
            val backupFile = File(workspace, "$name.bak")
            FileInputStream(destination).use { source ->
                FileOutputStream(backupFile).use { target -> copyAndSync(source, target) }
            }
            backupFile
        } else null

        try {
            val digest = MessageDigest.getInstance("SHA-256")
            val header = ByteArray(16)
            var headerCount = 0
            var size = 0L
            FileOutputStream(temp).use { output ->
                val buffer = ByteArray(BUFFER_SIZE)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    if (count == 0) continue
                    if (headerCount < header.size) {
                        val take = minOf(count, header.size - headerCount)
                        System.arraycopy(buffer, 0, header, headerCount, take)
                        headerCount += take
                    }
                    digest.update(buffer, 0, count)
                    output.write(buffer, 0, count)
                    size += count
                }
                output.fd.sync()
            }
            require(size > 0L) { "File BIN kosong." }
            if (destination.exists()) require(destination.delete()) { "File workspace lama tidak dapat diganti." }
            require(temp.renameTo(destination)) { "File hasil impor gagal dipindahkan." }
            return BinImportResult(destination, backup, size, digest.digest().toHex(), header.copyOf(headerCount).toHex())
        } catch (error: Exception) {
            temp.delete()
            throw error
        }
    }

    fun export(file: File, output: OutputStream) {
        require(file.isFile && file.length() > 0L) { "File workspace tidak ditemukan atau kosong." }
        FileInputStream(file).use { copyAndSync(it, output) }
        output.flush()
    }

    fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { input ->
            val buffer = ByteArray(BUFFER_SIZE)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                if (count > 0) digest.update(buffer, 0, count)
            }
        }
        return digest.digest().toHex()
    }

    private fun copyAndSync(input: InputStream, output: OutputStream) {
        val buffer = ByteArray(BUFFER_SIZE)
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            if (count > 0) output.write(buffer, 0, count)
        }
        if (output is FileOutputStream) output.fd.sync()
    }

    private fun ByteArray.toHex(): String =
        joinToString("") { "%02x".format(Locale.ROOT, it.toInt() and 0xff) }
}

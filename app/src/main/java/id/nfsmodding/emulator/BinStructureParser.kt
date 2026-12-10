package id.nfsmodding.emulator

import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream

data class BinSignatureHit(val offset: Long, val name: String, val hex: String)
data class BinAnalysis(val fileName: String, val fileSize: Long, val scannedBytes: Long, val truncated: Boolean, val hits: List<BinSignatureHit>) {
    fun report(): String = buildString {
        appendLine("File: $fileName")
        appendLine("Ukuran: $fileSize byte")
        appendLine("Dipindai: $scannedBytes byte" + if (truncated) " (batas pemindaian)" else "")
        appendLine("Penanda dikenal: ${hits.size}")
        if (hits.isEmpty()) append("Tidak ditemukan signature yang dikenali. Ini bukan bukti file rusak; format mungkin memakai indeks/offset tanpa magic.")
        else hits.forEach { hit ->
            appendLine()
            append("0x${hit.offset.toString(16).uppercase().padStart(8, '0')}  ${hit.name}  [${hit.hex}]")
        }
    }
}

/** Read-only streaming scanner. It does not infer chunk sizes, decompress, or modify the input. */
object BinStructureParser {
    private const val BUFFER_SIZE = 256 * 1024
    private const val MAX_SCAN_BYTES = 2L * 1024 * 1024 * 1024
    private const val MAX_HITS = 20_000
    private data class Signature(val name: String, val bytes: Int)

    private val signatures = listOf(
        Signature("TPK container v3 (BE)", 0xB3320003.toInt()),
        Signature("TPK container v2 (BE)", 0xB3320002.toInt()),
        Signature("BIN marker 0xB3300000 (BE)", 0xB3300000.toInt()),
        Signature("Descriptor marker 0x33310003 (BE)", 0x33310003),
        Signature("JDLZ compression", 0x4A444C5A),
        Signature("HUFF marker (ASCII)", 0x48554646),
        Signature("TPK container v3 (LE)", 0x030032B3),
        Signature("TPK container v2 (LE)", 0x020032B3),
        Signature("BIN marker 0xB3300000 (LE)", 0x000030B3),
        Signature("Descriptor marker 0x33310003 (LE)", 0x03003133)
    ).associateBy { it.bytes }

    fun analyze(file: File): BinAnalysis {
        require(file.isFile && file.length() > 0L) { "File BIN tidak ditemukan atau kosong." }
        val hits = ArrayList<BinSignatureHit>()
        val window = ByteArray(4)
        var count = 0
        var offset = 0L
        var scanned = 0L
        val limit = minOf(file.length(), MAX_SCAN_BYTES)
        BufferedInputStream(FileInputStream(file), BUFFER_SIZE).use { input ->
            while (offset < limit && hits.size < MAX_HITS) {
                val value = input.read()
                if (value < 0) break
                window[count % 4] = value.toByte()
                count++
                offset++
                if (count >= 4) {
                    val a = window[(count - 4) % 4].toInt() and 255
                    val b = window[(count - 3) % 4].toInt() and 255
                    val c = window[(count - 2) % 4].toInt() and 255
                    val d = window[(count - 1) % 4].toInt() and 255
                    val word = (a shl 24) or (b shl 16) or (c shl 8) or d
                    val signature = signatures[word]
                    if (signature != null) {
                        val hex = listOf(a, b, c, d).joinToString("") { "%02X".format(it) }
                        hits.add(BinSignatureHit(offset - 4, signature.name, hex))
                    }
                }
                scanned = offset
            }
        }
        return BinAnalysis(file.name, file.length(), scanned, file.length() > scanned, hits)
    }
}

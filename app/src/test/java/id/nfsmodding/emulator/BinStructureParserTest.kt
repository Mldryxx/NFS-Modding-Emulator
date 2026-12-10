package id.nfsmodding.emulator

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class BinStructureParserTest {
    @Test fun findsKnownMarkersAndOffsets() {
        val file = File.createTempFile("nfs-bin-", ".bin")
        try {
            file.writeBytes(byteArrayOf(0x11,0x22,0x33,0x44,0xB3.toByte(),0x32,0,3,0x4A,0x44,0x4C,0x5A,3,0,0x32,0xB3.toByte()))
            val result = BinStructureParser.analyze(file)
            assertEquals(16L, result.scannedBytes)
            assertEquals(3, result.hits.size)
            assertEquals(4L, result.hits[0].offset)
            assertEquals("TPK container v3 (BE)", result.hits[0].name)
            assertEquals(8L, result.hits[1].offset)
            assertEquals("JDLZ compression", result.hits[1].name)
            assertEquals(12L, result.hits[2].offset)
            assertFalse(result.truncated)
        } finally { file.delete() }
    }
    @Test fun handlesUnknownMarkers() {
        val file = File.createTempFile("nfs-bin-", ".bin")
        try {
            file.writeBytes(byteArrayOf(1,2,3,4,5,6))
            val result = BinStructureParser.analyze(file)
            assertTrue(result.hits.isEmpty())
            assertTrue(result.report().contains("Tidak ditemukan signature"))
        } finally { file.delete() }
    }
}

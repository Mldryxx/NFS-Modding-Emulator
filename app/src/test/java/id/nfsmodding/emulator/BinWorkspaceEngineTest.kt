package id.nfsmodding.emulator

import org.junit.Assert.assertEquals
import org.junit.Test

class BinWorkspaceEngineTest {
    @Test
    fun sanitizesPathTraversalAndUnsupportedCharacters() {
        assertEquals("VINYLS.BIN", BinWorkspaceEngine.safeFileName("../../VINYLS.BIN"))
        assertEquals("car_data.bin", BinWorkspaceEngine.safeFileName("car:data.bin"))
        assertEquals("nfs_archive.bin", BinWorkspaceEngine.safeFileName("..."))
    }
}

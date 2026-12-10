package id.nfsmodding.emulator

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RuntimeArchivePathTest {
    @Test fun acceptsNormalRelativePaths() {
        assertTrue(RuntimePackageInspector.isSafeArchivePath("rootfs/usr/bin/wine"))
        assertTrue(RuntimePackageInspector.isSafeArchivePath("rootfs/usr/lib/"))
    }

    @Test fun rejectsTraversalAndAbsolutePaths() {
        assertFalse(RuntimePackageInspector.isSafeArchivePath("../outside"))
        assertFalse(RuntimePackageInspector.isSafeArchivePath("rootfs/../../outside"))
        assertFalse(RuntimePackageInspector.isSafeArchivePath("/absolute/path"))
        assertFalse(RuntimePackageInspector.isSafeArchivePath("C:/windows/system32"))
        assertFalse(RuntimePackageInspector.isSafeArchivePath("rootfs\\..\\outside"))
    }

    @Test fun rejectsEmptyAndDotSegments() {
        assertFalse(RuntimePackageInspector.isSafeArchivePath(""))
        assertFalse(RuntimePackageInspector.isSafeArchivePath("rootfs/./bin"))
        assertFalse(RuntimePackageInspector.isSafeArchivePath("rootfs//bin"))
    }
}

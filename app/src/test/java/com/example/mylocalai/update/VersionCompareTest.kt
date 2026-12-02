package com.example.mylocalai.update

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionCompareTest {

    @Test fun newerPatch() { assertTrue(VersionCompare.isNewer("1.0.1", "1.0.0")) }
    @Test fun newerMinor() { assertTrue(VersionCompare.isNewer("1.1.0", "1.0.9")) }
    @Test fun newerMajor() { assertTrue(VersionCompare.isNewer("2.0.0", "1.9.9")) }
    @Test fun equal() { assertFalse(VersionCompare.isNewer("1.0.0", "1.0.0")) }
    @Test fun older() { assertFalse(VersionCompare.isNewer("0.9.9", "1.0.0")) }
    @Test fun olderMinor() { assertFalse(VersionCompare.isNewer("1.0.9", "1.1.0")) }

    @Test fun leadingVStripped() { assertTrue(VersionCompare.isNewer("v1.0.1", "1.0.0")) }
    @Test fun currentWithV() { assertTrue(VersionCompare.isNewer("1.0.1", "v1.0.0")) }
    @Test fun bothWithV() { assertFalse(VersionCompare.isNewer("v1.0.0", "v1.0.0")) }

    @Test fun buildMetadataIgnored() { assertFalse(VersionCompare.isNewer("1.0.0+build5", "1.0.0")) }
    @Test fun buildMetadataOnBoth() { assertTrue(VersionCompare.isNewer("1.0.1+x", "1.0.0+y")) }

    @Test fun releaseBeatsPrereleaseSameCore() { assertTrue(VersionCompare.isNewer("1.0.0", "1.0.0-rc.1")) }
    @Test fun prereleaseNotNewerThanRelease() { assertFalse(VersionCompare.isNewer("1.0.0-rc.1", "1.0.0")) }
    @Test fun newerPrereleaseVersion() { assertTrue(VersionCompare.isNewer("1.0.1-rc.1", "1.0.0")) }
    @Test fun prereleaseOrdering() { assertTrue(VersionCompare.isNewer("1.0.0-rc.2", "1.0.0-rc.1")) }

    @Test fun differentSegmentCounts() { assertTrue(VersionCompare.isNewer("1.0.1", "1.0")) }
    @Test fun differentSegmentCountsOlder() { assertFalse(VersionCompare.isNewer("1.0", "1.0.1")) }
    @Test fun shortVsLongEqual() { assertFalse(VersionCompare.isNewer("1.0.0.0", "1.0.0")) }

    @Test fun nullCandidate() { assertFalse(VersionCompare.isNewer(null, "1.0.0")) }
    @Test fun nullCurrent() { assertFalse(VersionCompare.isNewer("1.0.1", null)) }
    @Test fun blankCandidate() { assertFalse(VersionCompare.isNewer("", "1.0.0")) }
    @Test fun blankCurrent() { assertFalse(VersionCompare.isNewer("1.0.1", "")) }
    @Test fun whitespaceTrimmed() { assertTrue(VersionCompare.isNewer(" 1.0.1 ", "1.0.0")) }

    @Test fun normalize() {
        assertEquals("1.0.0", VersionCompare.normalize("v1.0.0"))
        assertEquals("1.0.0", VersionCompare.normalize("1.0.0+build"))
        assertEquals("1.0.0-rc.1", VersionCompare.normalize("v1.0.0-rc.1"))
    }

    private fun assertEquals(expected: String, actual: String) = org.junit.Assert.assertEquals(expected, actual)
}

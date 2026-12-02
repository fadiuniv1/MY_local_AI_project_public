package com.example.mylocalai.update

/**
 * Compare semantic-version-like strings for update checks.
 * Tolerates leading "v", build metadata ("+..."), prerelease ("-rc.1"),
 * and non-numeric segments. Returns true if [candidate] is strictly newer
 * than [current]. Pure and side-effect free.
 */
object VersionCompare {

    fun isNewer(candidate: String?, current: String?): Boolean {
        val c = normalize(candidate)
        val cur = normalize(current)
        if (c.isEmpty() || cur.isEmpty()) return false
        if (c == cur) return false

        val (cMain, cPre) = splitPrerelease(c)
        val (curMain, curPre) = splitPrerelease(cur)

        val cParts = numericParts(cMain)
        val curParts = numericParts(curMain)
        val n = maxOf(cParts.size, curParts.size)
        for (i in 0 until n) {
            val a = cParts.getOrElse(i) { 0 }
            val b = curParts.getOrElse(i) { 0 }
            if (a != b) return a > b
        }
        // Same numeric core: a release (no prerelease) beats a prerelease.
        if (cPre.isEmpty() && curPre.isNotEmpty()) return true
        if (cPre.isNotEmpty() && curPre.isEmpty()) return false
        // Compare prerelease identifiers lexicographically when numeric core ties.
        return cPre > curPre
    }

    /** Strip leading 'v', surrounding whitespace, and build metadata. */
    fun normalize(version: String?): String {
        if (version == null) return ""
        var v = version.trim()
        if (v.startsWith("v", ignoreCase = true)) v = v.substring(1)
        val plus = v.indexOf('+')
        if (plus >= 0) v = v.substring(0, plus)
        return v.trim()
    }

    private fun splitPrerelease(version: String): Pair<String, String> {
        val dash = version.indexOf('-')
        return if (dash >= 0) version.substring(0, dash) to version.substring(dash + 1)
        else version to ""
    }

    private fun numericParts(core: String): List<Int> =
        core.split('.', '-', '_').mapNotNull { seg ->
            seg.takeWhile { it.isDigit() }.toIntOrNull()
        }
}

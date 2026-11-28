package com.example.mylocalai.util

/**
 * Debounces bridge reachability so a single failed probe never flips the UI to
 * "offline". Two consecutive failures are required; one success restores it.
 */
class ConnectionHealthTracker(private val failuresToOffline: Int = 2) {
    var isReachable: Boolean = true
        private set

    private var consecutiveFailures: Int = 0

    /** Returns true only when the public state actually changed. */
    fun record(success: Boolean): Boolean {
        if (success) {
            consecutiveFailures = 0
            if (isReachable) return false
            isReachable = true
            return true
        }
        consecutiveFailures++
        if (isReachable && consecutiveFailures >= failuresToOffline) {
            isReachable = false
            return true
        }
        return false
    }

    fun reset() {
        isReachable = true
        consecutiveFailures = 0
    }
}

/** A Tailscale/VPN route is usable even when general internet validation is absent. */
object NetworkClassifier {
    fun isUsable(hasInternet: Boolean, validated: Boolean, isVpn: Boolean): Boolean =
        hasInternet && (validated || isVpn)
}

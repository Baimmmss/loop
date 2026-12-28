package com.metrolist.shared.utils

/** loop. has no crash-reporting service, and its reports must not go to upstream Metrolist's. */
fun isCrashReportingAvailable(): Boolean = false

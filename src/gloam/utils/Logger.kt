package com.gloam.utils

import org.slf4j.LoggerFactory

object Logger {
    private val log = LoggerFactory.getLogger("gloam")

    fun info(message: String, throwable: Throwable? = null) {
        if (throwable != null) log.info(message, throwable) else log.info(message)
    }

    fun warn(message: String, throwable: Throwable? = null) {
        if (throwable != null) log.warn(message, throwable) else log.warn(message)
    }

    fun error(message: String, throwable: Throwable? = null) {
        if (throwable != null) log.error(message, throwable) else log.error(message)
    }

    fun debug(message: String) {
        log.debug(message)
    }
}

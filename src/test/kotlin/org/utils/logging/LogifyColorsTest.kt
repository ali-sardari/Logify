package org.utils.logging

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class LogifyColorsTest {

    @Test
    fun resetColorIsCorrectAnsiCode() = assertEquals("\u001B[0m", LogifyColors.RESET_COLOR)

    @Test
    fun debugColorIsCorrectAnsiCode() = assertEquals("\u001B[38;2;41;153;153m", LogifyColors.DEBUG_COLOR)

    @Test
    fun errorColorIsCorrectAnsiCode() = assertEquals("\u001B[31m", LogifyColors.ERROR_COLOR)

    @Test
    fun warnColorIsCorrectAnsiCode() = assertEquals("\u001B[33m", LogifyColors.WARN_COLOR)

    @Test
    fun infoColorIsCorrectAnsiCode() = assertEquals("\u001B[32m", LogifyColors.INFO_COLOR)
}

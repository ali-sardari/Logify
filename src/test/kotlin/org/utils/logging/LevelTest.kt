package org.utils.logging

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.util.logging.Level as JulLevel

class LevelTest {

    // --- Enum value/color properties ---

    @Test
    fun debugHasCorrectValue() = assertEquals("D", Level.DEBUG.value)

    @Test
    fun infoHasCorrectValue() = assertEquals("I", Level.INFO.value)

    @Test
    fun warningHasCorrectValue() = assertEquals("W", Level.WARNING.value)

    @Test
    fun errorHasCorrectValue() = assertEquals("E", Level.ERROR.value)

    @Test
    fun debugHasCorrectColor() = assertEquals(LogifyColors.DEBUG_COLOR, Level.DEBUG.color)

    @Test
    fun infoHasCorrectColor() = assertEquals(LogifyColors.INFO_COLOR, Level.INFO.color)

    @Test
    fun warningHasCorrectColor() = assertEquals(LogifyColors.WARN_COLOR, Level.WARNING.color)

    @Test
    fun errorHasCorrectColor() = assertEquals(LogifyColors.ERROR_COLOR, Level.ERROR.color)

    @Test
    fun allEnumValuesPresent() = assertEquals(4, Level.entries.size)

    // --- JUL Level.toLogifyLevel() extension ---

    @Test
    fun julFineMapsToDEBUG() = assertEquals(Level.DEBUG, JulLevel.FINE.toLogifyLevel())

    @Test
    fun julInfoMapsToINFO() = assertEquals(Level.INFO, JulLevel.INFO.toLogifyLevel())

    @Test
    fun julWarningMapsToWARNING() = assertEquals(Level.WARNING, JulLevel.WARNING.toLogifyLevel())

    @Test
    fun julSevereMapsToERROR() = assertEquals(Level.ERROR, JulLevel.SEVERE.toLogifyLevel())

    @Test
    fun julUnknownMapsToINFO() = assertEquals(Level.INFO, JulLevel.ALL.toLogifyLevel())

    @Test
    fun julOffMapsToINFO() = assertEquals(Level.INFO, JulLevel.OFF.toLogifyLevel())

    // --- Level.toLoggingLevel() extension ---

    @Test
    fun debugMapsToFine() = assertEquals(JulLevel.FINE, Level.DEBUG.toLoggingLevel())

    @Test
    fun infoMapsToJulInfo() = assertEquals(JulLevel.INFO, Level.INFO.toLoggingLevel())

    @Test
    fun warningMapsToJulWarning() = assertEquals(JulLevel.WARNING, Level.WARNING.toLoggingLevel())

    @Test
    fun errorMapsToSevere() = assertEquals(JulLevel.SEVERE, Level.ERROR.toLoggingLevel())
}

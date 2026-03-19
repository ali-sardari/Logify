package org.utils.logging

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class LogifyTest {

    // Record which levels were passed to log() by custom loggers
    private val loggedLevels = mutableListOf<Level>()
    private val loggedMessages = mutableListOf<String>()

    private fun makeSpyLogger(): Logify.DebugLogger = object : Logify.DebugLogger() {
        override fun log(level: Level, tag: String?, message: String, t: Throwable?) {
            loggedLevels.add(level)
            loggedMessages.add(message)
        }
    }

    @BeforeEach
    fun setUp() {
        loggedLevels.clear()
        loggedMessages.clear()
        // Reset global filters to allow all levels/tags
        Logify.setLoggableLevels(emptyArray())
        Logify.setLoggableTags(emptyArray())
    }

    @AfterEach
    fun tearDown() {
        // Restore permissive state so other tests are not affected
        Logify.setLoggableLevels(emptyArray())
        Logify.setLoggableTags(emptyArray())
        Logify.initialize()
        Logify.enableLogging()
    }

    // -----------------------------------------------------------------------
    // initialize() variants
    // -----------------------------------------------------------------------

    @Test
    fun initializeNoArgsDoesNotThrow() {
        assertDoesNotThrow { Logify.initialize() }
    }

    @Test
    fun initializeWithBaseTagDoesNotThrow() {
        assertDoesNotThrow { Logify.initialize("TestApp") }
    }

    @Test
    fun initializeWithBaseTagAndLogPathDoesNotThrow() {
        assertDoesNotThrow { Logify.initialize("TestApp", null as String?) }
    }

    @Test
    fun initializeWithSystemStyleDoesNotThrow() {
        assertDoesNotThrow { Logify.initialize(true) }
    }

    @Test
    fun initializeWithBaseTagAndSystemStyleDoesNotThrow() {
        assertDoesNotThrow { Logify.initialize("TestApp", false) }
    }

    @Test
    fun initializeWithCustomILoggerDoesNotThrow() {
        assertDoesNotThrow { Logify.initialize(makeSpyLogger()) }
    }

    // -----------------------------------------------------------------------
    // Logging methods — low-level via custom spy logger
    // -----------------------------------------------------------------------

    @Test
    fun debugMessageIsLogged() {
        Logify.initialize(makeSpyLogger())
        Logify.d("debug msg")
        assertTrue(loggedLevels.contains(Level.DEBUG))
    }

    @Test
    fun infoMessageIsLogged() {
        Logify.initialize(makeSpyLogger())
        Logify.i("info msg")
        assertTrue(loggedLevels.contains(Level.INFO))
    }

    @Test
    fun warnMessageIsLogged() {
        Logify.initialize(makeSpyLogger())
        Logify.w("warn msg")
        assertTrue(loggedLevels.contains(Level.WARNING))
    }

    @Test
    fun errorMessageIsLogged() {
        Logify.initialize(makeSpyLogger())
        Logify.e("error msg")
        assertTrue(loggedLevels.contains(Level.ERROR))
    }

    @Test
    fun logWithThrowableAndMessage() {
        Logify.initialize(makeSpyLogger())
        Logify.e(RuntimeException("boom"), "Error occurred")
        assertTrue(loggedLevels.contains(Level.ERROR))
    }

    @Test
    fun logWithThrowableOnly() {
        Logify.initialize(makeSpyLogger())
        Logify.d(RuntimeException("oops"))
        assertTrue(loggedLevels.contains(Level.DEBUG))
    }

    @Test
    fun logWithFormatArgs() {
        Logify.initialize(makeSpyLogger())
        Logify.i("Value: %s count: %d", "test", 42)
        assertTrue(loggedMessages.any { it.contains("Value: test count: 42") })
    }

    @Test
    fun nullMessageWithNoThrowableIsIgnored() {
        Logify.initialize(makeSpyLogger())
        Logify.d(null as String?)
        assertTrue(loggedLevels.isEmpty(), "Null message with no throwable should not call log()")
    }

    @Test
    fun longMessageOverFourThousandCharsIsLogged() {
        Logify.initialize(makeSpyLogger())
        val longMsg = "x".repeat(5000)
        Logify.d(longMsg)
        assertTrue(loggedLevels.isNotEmpty(), "Long message should still result in log() calls")
    }

    // -----------------------------------------------------------------------
    // Direct spy logger (not via MainLogger) — tests ILogger behaviour
    // -----------------------------------------------------------------------

    @Test
    fun directSpyLoggerReceivesDebugCall() {
        val spy = makeSpyLogger()
        spy.d("hello")
        assertTrue(loggedLevels.contains(Level.DEBUG))
    }

    @Test
    fun directSpyLoggerInfoWithThrowableAndMessage() {
        val spy = makeSpyLogger()
        spy.i(RuntimeException("test"), "something went wrong")
        assertTrue(loggedLevels.contains(Level.INFO))
    }

    // -----------------------------------------------------------------------
    // disableLogging / enableLogging
    // -----------------------------------------------------------------------

    @Test
    fun disableLoggingPreventsLogCalls() {
        Logify.initialize(makeSpyLogger())
        Logify.disableLogging()
        Logify.d("should not log")
        Logify.i("should not log either")
        assertTrue(loggedLevels.isEmpty(), "No log() calls expected after disableLogging()")
    }

    @Test
    fun enableLoggingRestoresLogCalls() {
        Logify.initialize(makeSpyLogger())
        Logify.disableLogging()
        Logify.enableLogging()
        Logify.i("should log again")
        assertTrue(loggedLevels.contains(Level.INFO))
    }

    // -----------------------------------------------------------------------
    // setLoggableLevels filtering
    // -----------------------------------------------------------------------

    @Test
    fun levelFilterAllowsMatchingLevel() {
        Logify.initialize(makeSpyLogger())
        Logify.setLoggableLevels(arrayOf(Level.ERROR))
        Logify.e("error allowed")
        assertTrue(loggedLevels.contains(Level.ERROR))
    }

    @Test
    fun levelFilterBlocksNonMatchingLevel() {
        Logify.initialize(makeSpyLogger())
        Logify.setLoggableLevels(arrayOf(Level.ERROR))
        Logify.d("debug blocked")
        Logify.i("info blocked")
        Logify.w("warn blocked")
        assertFalse(loggedLevels.contains(Level.DEBUG))
        assertFalse(loggedLevels.contains(Level.INFO))
        assertFalse(loggedLevels.contains(Level.WARNING))
    }

    @Test
    fun emptyLoggableLevelsAllowsAll() {
        Logify.initialize(makeSpyLogger())
        Logify.setLoggableLevels(emptyArray())
        Logify.d("debug")
        Logify.i("info")
        Logify.w("warn")
        Logify.e("error")
        assertEquals(4, loggedLevels.size)
    }

    // -----------------------------------------------------------------------
    // setLoggableTags filtering
    // -----------------------------------------------------------------------

    @Test
    fun tagFilterBlocksUntaggedMessages() {
        val spy = makeSpyLogger()
        Logify.initialize(spy)
        Logify.setLoggableTags(arrayOf("AllowedTag"))
        // Logging without an explicit tag — tag is derived from stack frame, not "AllowedTag"
        Logify.d("no explicit tag")
        assertTrue(loggedLevels.isEmpty(), "Untagged message should be blocked when tag filter is active")
    }

    @Test
    fun tagFilterAllowsExplicitTag() {
        Logify.initialize(makeSpyLogger())
        Logify.setLoggableTags(arrayOf("AllowedTag"))
        Logify.tag("AllowedTag").d("tagged message")
        assertTrue(loggedLevels.contains(Level.DEBUG))
    }

    @Test
    fun emptyTagFilterAllowsAll() {
        Logify.initialize(makeSpyLogger())
        Logify.setLoggableTags(emptyArray())
        Logify.d("untagged is fine")
        assertTrue(loggedLevels.isNotEmpty())
    }

    // -----------------------------------------------------------------------
    // tag() helper
    // -----------------------------------------------------------------------

    @Test
    fun tagReturnsNonNullLogger() {
        Logify.initialize()
        assertNotNull(Logify.tag("MyTag"))
    }

    // -----------------------------------------------------------------------
    // measureTimeMillis
    // -----------------------------------------------------------------------

    @Test
    fun measureTimeMillisExecutesBlock() {
        Logify.initialize(makeSpyLogger())
        var executed = false
        Logify.measureTimeMillis { executed = true }
        assertTrue(executed)
    }

    @Test
    fun measureTimeMillisReturnsSensibleElapsed() {
        Logify.initialize(makeSpyLogger())
        val elapsed = Logify.measureTimeMillis { Thread.sleep(20) }
        assertTrue(elapsed >= 20, "Expected elapsed >= 20ms, got $elapsed")
    }

    @Test
    fun measureTimeMillisWithTagExecutesBlock() {
        Logify.initialize(makeSpyLogger())
        var executed = false
        Logify.measureTimeMillis("Perf") { executed = true }
        assertTrue(executed)
    }

    @Test
    fun measureTimeMillisLogsTimeMessage() {
        Logify.initialize(makeSpyLogger())
        Logify.measureTimeMillis { /* nothing */ }
        assertTrue(loggedMessages.any { it.contains("Time taken") })
    }
}

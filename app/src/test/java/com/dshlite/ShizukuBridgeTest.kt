package com.dshlite

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.io.OutputStream

class ShizukuBridgeTest {
    /** 模拟 ShizukuRemoteProcess：带超时的 waitFor 会走 exitValue 并抛 "process hasn't exited"。 */
    private class RemoteLikeProcess(private val delayMs: Long) : Process() {
        private val out = ByteArrayInputStream("ok".toByteArray())

        override fun getOutputStream(): OutputStream = OutputStream.nullOutputStream()
        override fun getInputStream(): InputStream = out
        override fun getErrorStream(): InputStream = ByteArrayInputStream(ByteArray(0))
        override fun waitFor(): Int { Thread.sleep(delayMs); return 0 }
        override fun exitValue(): Int = throw IllegalThreadStateException("process hasn't exited")
        override fun destroy() {}
    }

    @Test fun collectOutputDoesNotUseTimedWaitForWhichCallsExitValue() {
        val text = ShizukuBridge.collectOutput(RemoteLikeProcess(20), 1000)
        assertTrue("should contain command output, got: $text", text.contains("ok"))
        assertFalse("should not be reported as failure", text.contains("process hasn't exited"))
        assertFalse("should finish via blocking waitFor, not hit the timeout path", text.contains("超时"))
    }

    @Test fun collectOutputReportsTimeoutAndDestroy() {
        val text = ShizukuBridge.collectOutput(RemoteLikeProcess(500), 10)
        assertTrue("should be marked timeout, got: $text", text.contains("超时"))
    }
}

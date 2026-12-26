package com.mystx.indriya

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ElderTaskTest {
    @Test fun visibleChoicesMatchSpeech() {
        ElderTask.entries.forEach { assertEquals(it, ElderTask.fromSpeech(it.label)) }
        assertEquals(ElderTask.Call, ElderTask.fromSpeech("  CALL   my son! "))
    }

    @Test fun supportedLocalPhrases() {
        assertEquals(ElderTask.Read, ElderTask.fromSpeech("మెసేజ్ చదువు"))
        assertEquals(ElderTask.Remember, ElderTask.fromSpeech("గుర్తు పెట్టుకో"))
        assertEquals(ElderTask.Call, ElderTask.fromSpeech("कॉल करो।"))
        assertEquals(ElderTask.Remember, ElderTask.fromSpeech("याद रखो"))
    }

    @Test fun ambiguousOrSensitiveRequestsStayOnHome() {
        for (words in listOf("", "don't call", "call or read message", "read my OTP", "remember 123456")) {
            assertNull(ElderTask.fromSpeech(words))
        }
    }
}

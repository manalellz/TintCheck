package com.example.tintvision

import com.example.tintvision.data.repository.AiAssistantRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AiAssistantTest {

    private val repository = AiAssistantRepository()

    @Test
    fun testAiAssistantDistinctResponses() = runBlocking {
        val msg1 = "slm"
        val msg2 = "What is VLT?"
        val msg3 = "Bonjour"
        val msg4 = "شنو الفرق بين 20% و 70% VLT؟"
        val msg5 = "Explain ceramic window tint."

        val resp1 = repository.generateResponse(msg1)
        val resp2 = repository.generateResponse(msg2)
        val resp3 = repository.generateResponse(msg3)
        val resp4 = repository.generateResponse(msg4)
        val resp5 = repository.generateResponse(msg5)

        println("Test Message 1: \"$msg1\" -> Response: $resp1\n")
        println("Test Message 2: \"$msg2\" -> Response: $resp2\n")
        println("Test Message 3: \"$msg3\" -> Response: $resp3\n")
        println("Test Message 4: \"$msg4\" -> Response: $resp4\n")
        println("Test Message 5: \"$msg5\" -> Response: $resp5\n")

        // Verify that every response is unique and not equal to each other
        assertNotEquals(resp1, resp2)
        assertNotEquals(resp2, resp3)
        assertNotEquals(resp3, resp4)
        assertNotEquals(resp4, resp5)

        // Verify relevance
        assertTrue("Greeting response should contain Arabic greeting", resp1.contains("وعليكم السلام") || resp1.contains("مرحباً"))
        assertTrue("VLT response should explain Visible Light Transmission", resp2.contains("Visible Light Transmission"))
        assertTrue("French response should greet in French", resp3.contains("Bonjour"))
        assertTrue("Comparison response should contain 20% and 70%", resp4.contains("20%") && resp4.contains("70%"))
        assertTrue("Ceramic response should explain Ceramic Window Tint", resp5.contains("Ceramic Window Tint") || resp5.contains("Infrared"))
    }
}

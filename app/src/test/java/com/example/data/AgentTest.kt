package com.example.data

import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for the Agent and AgentProvider classes.
 */
class AgentTest {

    @Test
    fun agentProvider_containsAllSpecialists() {
        val agents = AgentProvider.agents
        
        assertTrue("Should have multiple specialists", agents.size > 20)
        
        // Verify some key specialists exist
        val specialistIds = agents.map { it.id }
        
        assertTrue("Should have cardiology specialist", specialistIds.contains("cardiology"))
        assertTrue("Should have neurology specialist", specialistIds.contains("neurology"))
        assertTrue("Should have dermatology specialist", specialistIds.contains("dermatology"))
        assertTrue("Should have psychology specialist", specialistIds.contains("psychology"))
        assertTrue("Should have internal medicine specialist", specialistIds.contains("internal"))
        assertTrue("Should have GP specialist", specialistIds.contains("gp"))
    }

    @Test
    fun getAgentById_existingAgent() {
        val cardiologist = AgentProvider.getAgentById("cardiology")
        
        assertNotNull("Cardiologist should exist", cardiologist)
        assertEquals("cardiology", cardiologist!!.id)
        assertEquals("قلب و عروق", cardiologist.name)
        assertTrue(cardiologist.title.contains("قلب"))
    }

    @Test
    fun getAgentById_nonExistingAgent() {
        val unknown = AgentProvider.getAgentById("unknown_specialty")
        
        assertNull("Unknown specialist should return null", unknown)
    }

    @Test
    fun agentDataClass_properties() {
        val testAgent = Agent(
            id = "test_id",
            name = "Test Name",
            title = "Test Title",
            iconName = "TestIcon",
            colorHex = "#FF0000",
            description = "Test Description",
            capabilities = listOf("Capability 1", "Capability 2")
        )
        
        assertEquals("test_id", testAgent.id)
        assertEquals("Test Name", testAgent.name)
        assertEquals("Test Title", testAgent.title)
        assertEquals("TestIcon", testAgent.iconName)
        assertEquals("#FF0000", testAgent.colorHex)
        assertEquals("Test Description", testAgent.description)
        assertEquals(2, testAgent.capabilities.size)
        assertEquals("Capability 1", testAgent.capabilities[0])
        assertEquals("Capability 2", testAgent.capabilities[1])
    }

    @Test
    fun allAgents_haveValidProperties() {
        val agents = AgentProvider.agents
        
        for (agent in agents) {
            assertTrue("ID should not be empty", agent.id.isNotEmpty())
            assertTrue("Name should not be empty", agent.name.isNotEmpty())
            assertTrue("Title should not be empty", agent.title.isNotEmpty())
            assertTrue("Icon name should not be empty", agent.iconName.isNotEmpty())
            assertTrue("Color hex should start with #", agent.colorHex.startsWith("#"))
            assertTrue("Color hex should be valid length", agent.colorHex.length == 7)
            assertTrue("Description should not be empty", agent.description.isNotEmpty())
            assertTrue("Should have at least one capability", agent.capabilities.isNotEmpty())
        }
    }

    @Test
    fun allAgents_haveUniqueIds() {
        val agents = AgentProvider.agents
        val ids = agents.map { it.id }
        val uniqueIds = ids.distinct()
        
        assertEquals("All agent IDs should be unique", ids.size, uniqueIds.size)
    }

    @Test
    fun specificAgents_verification() {
        // Test psychiatry agent
        val psychiatrist = AgentProvider.getAgentById("psychiatry")
        assertNotNull(psychiatrist)
        assertEquals("روانپزشکی", psychiatrist!!.name)
        assertTrue(psychiatrist.capabilities.any { it.contains("دارو") })
        
        // Test pediatrics agent
        val pediatrician = AgentProvider.getAgentById("pediatrics")
        assertNotNull(pediatrician)
        assertEquals("کودکان", pediatrician!!.name)
        assertTrue(pediatrician.capabilities.any { it.contains("اطفال") || it.contains("رشد") })
        
        // Test oncology agent
        val oncologist = AgentProvider.getAgentById("oncology")
        assertNotNull(oncologist)
        assertEquals("خون و سرطان", oncologist!!.name)
        assertTrue(oncologist.capabilities.any { it.contains("شیمیدرمانی") || it.contains("سرطان") })
    }
}

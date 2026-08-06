package com.example.data

import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for the DiagnosisEngine class.
 * Tests the system instruction building and offline simulation generation.
 */
class DiagnosisEngineTest {

    @Test
    fun buildSystemInstruction_containsHeader() {
        // Test that all specialist instructions contain the common header
        val specialists = listOf("psychology", "cardiology", "neurology", "gp", "dermatology")
        
        for (specialistId in specialists) {
            val instruction = DiagnosisEngine.buildSystemInstruction(specialistId)
            
            assertTrue(
                "Instruction for $specialistId should contain system header",
                instruction.contains("پلتفرم هوش پزشکی رهاورد سیمرغ")
            )
            assertTrue(
                "Instruction for $specialistId should contain commission mission",
                instruction.contains("کمیسیون فوقتخصصی")
            )
        }
    }

    @Test
    fun buildSystemInstruction_psychologySpecialist() {
        val instruction = DiagnosisEngine.buildSystemInstruction("psychology")
        
        assertTrue(
            "Psychology specialist should mention روانشناسی بالینی",
            instruction.contains("روانشناسی بالینی")
        )
        assertTrue(
            "Psychology specialist should focus on behavioral patterns",
            instruction.contains("الگوهای رفتاری")
        )
        assertTrue(
            "Psychology specialist should include strict response rule",
            instruction.contains("قانون بسیار مهم")
        )
    }

    @Test
    fun buildSystemInstruction_cardiologySpecialist() {
        val instruction = DiagnosisEngine.buildSystemInstruction("cardiology")
        
        assertTrue(
            "Cardiology specialist should mention قلب و عروق",
            instruction.contains("قلب و عروق")
        )
        assertTrue(
            "Cardiology specialist should include pharmacology rules",
            instruction.contains("پروتکل تجویز دارو و فارماکولوژی")
        )
        assertTrue(
            "Cardiology specialist should mention ECG interpretation",
            instruction.contains("تفسیر ECG")
        )
    }

    @Test
    fun buildSystemInstruction_neurologySpecialist() {
        val instruction = DiagnosisEngine.buildSystemInstruction("neurology")
        
        assertTrue(
            "Neurology specialist should include image analysis rules",
            instruction.contains("پروتکل تحلیل تصاویر پزشکی")
        )
        assertTrue(
            "Neurology specialist should include pharmacology rules",
            instruction.contains("پروتکل تجویز دارو و فارماکولوژی")
        )
        assertTrue(
            "Neurology specialist should mention MRI interpretation",
            instruction.contains("تفسیر MRI")
        )
    }

    @Test
    fun buildSystemInstruction_dermatologySpecialist() {
        val instruction = DiagnosisEngine.buildSystemInstruction("dermatology")
        
        assertTrue(
            "Dermatology specialist should include image analysis rules",
            instruction.contains("پروتکل تحلیل تصاویر پزشکی")
        )
        assertTrue(
            "Dermatology specialist should focus on skin lesions",
            instruction.contains("ضایعات پوستی")
        )
    }

    @Test
    fun buildSystemInstruction_unknownSpecialist() {
        // Test with an unknown specialist ID
        val instruction = DiagnosisEngine.buildSystemInstruction("unknown_specialty")
        
        assertTrue(
            "Unknown specialist should still contain system header",
            instruction.contains("پلتفرم هوش پزشکی رهاورد سیمرغ")
        )
        // Should not crash and should return base instructions
        assertNotNull(instruction)
    }

    @Test
    fun generateOfflineSimulation_cardiacSymptoms() {
        val cardiologist = AgentProvider.getAgentById("cardiology")!!
        val symptoms = "درد قفسه سینه و فشار قلب"
        
        val result = DiagnosisEngine.generateOfflineSimulation(
            symptoms = symptoms,
            specialist = cardiologist,
            imageType = null
        )
        
        assertTrue(
            "Cardiac symptoms should mention cardiovascular triage",
            result.contains("قلب") || result.contains("عروقی")
        )
        assertTrue(
            "Cardiac simulation should include Aspirin prescription",
            result.contains("آسپرین") || result.contains("Aspirin")
        )
        assertTrue(
            "Cardiac simulation should include Red Flags warning",
            result.contains("هشدارهای حیاتی") || result.contains("Red Flags")
        )
        assertTrue(
            "Result should contain Simorgh platform signature",
            result.contains("رهاورد سیمرغ")
        )
    }

    @Test
    fun generateOfflineSimulation_neurologicalSymptoms() {
        val neurologist = AgentProvider.getAgentById("neurology")!!
        val symptoms = "سردرد شدید و میگرن"
        
        val result = DiagnosisEngine.generateOfflineSimulation(
            symptoms = symptoms,
            specialist = neurologist,
            imageType = null
        )
        
        assertTrue(
            "Neurological symptoms should mention migraine or headache",
            result.contains("میگرن") || result.contains("سردرد")
        )
        assertTrue(
            "Neurological simulation should include Sumatriptan",
            result.contains("سوماتریپتان") || result.contains("Sumatriptan")
        )
    }

    @Test
    fun generateOfflineSimulation_skinSymptoms() {
        val dermatologist = AgentProvider.getAgentById("dermatology")!!
        val symptoms = "خارش پوست و حساسیت"
        
        val result = DiagnosisEngine.generateOfflineSimulation(
            symptoms = symptoms,
            specialist = dermatologist,
            imageType = null
        )
        
        assertTrue(
            "Skin symptoms should mention dermatitis or eczema",
            result.contains("درماتیت") || result.contains("اگزما")
        )
        assertTrue(
            "Skin simulation should include Hydrocortisone",
            result.contains("هیدروکورتیزون") || result.contains("Hydrocortisone")
        )
    }

    @Test
    fun generateOfflineSimulation_withChestXrayImage() {
        val gp = AgentProvider.getAgentById("gp")!!
        val symptoms = "تنفس سخت و سرفه"
        
        val result = DiagnosisEngine.generateOfflineSimulation(
            symptoms = symptoms,
            specialist = gp,
            imageType = SampleImageType.CHEST_XRAY
        )
        
        assertTrue(
            "Result should contain chest X-ray analysis protocol",
            result.contains("رادیوگرافی قفسه سینه") || result.contains("Chest X-Ray")
        )
        assertTrue(
            "Result should mention AI analysis disclaimer",
            result.contains("هوش مصنوعی") || result.contains("توسط پزشک تایید شود")
        )
    }

    @Test
    fun generateOfflineSimulation_withBrainMriImage() {
        val neurosurgeon = AgentProvider.getAgentById("neurosurgery")!!
        val symptoms = "سرگیجه و عدم تعادل"
        
        val result = DiagnosisEngine.generateOfflineSimulation(
            symptoms = symptoms,
            specialist = neurosurgeon,
            imageType = SampleImageType.BRAIN_MRI
        )
        
        assertTrue(
            "Result should contain brain MRI analysis protocol",
            result.contains("ام‌آر‌آی مغز") || result.contains("Brain MRI")
        )
    }

    @Test
    fun generateOfflineSimulation_withKneeXrayImage() {
        val orthopedic = AgentProvider.getAgentById("orthopedics")!!
        val symptoms = "درد زانو بعد از ورزش"
        
        val result = DiagnosisEngine.generateOfflineSimulation(
            symptoms = symptoms,
            specialist = orthopedic,
            imageType = SampleImageType.KNEE_XRAY
        )
        
        assertTrue(
            "Result should contain knee X-ray analysis protocol",
            result.contains("رادیوگرافی مفصل زانو") || result.contains("Knee X-Ray")
        )
    }

    @Test
    fun generateOfflineSimulation_withSkinLesionImage() {
        val dermatologist = AgentProvider.getAgentById("dermatology")!!
        val symptoms = "لکه تیره روی پوست بازو"
        
        val result = DiagnosisEngine.generateOfflineSimulation(
            symptoms = symptoms,
            specialist = dermatologist,
            imageType = SampleImageType.SKIN_LESION
        )
        
        assertTrue(
            "Result should contain skin lesion analysis protocol",
            result.contains("ضایعه پوستی") || result.contains("Skin Lesion")
        )
    }

    @Test
    fun generateOfflineSimulation_generalSymptoms() {
        val internist = AgentProvider.getAgentById("internal")!!
        val symptoms = "خستگی عمومی و ضعف"
        
        val result = DiagnosisEngine.generateOfflineSimulation(
            symptoms = symptoms,
            specialist = internist,
            imageType = null
        )
        
        assertTrue(
            "General symptoms should mention viral syndrome or vitamin deficiency",
            result.contains("عفونت ویروسی") || result.contains("ویتامین")
        )
        assertTrue(
            "General simulation should include Acetaminophen",
            result.contains("استامینوفن") || result.contains("Acetaminophen")
        )
        assertTrue(
            "General simulation should include Vitamin D3",
            result.contains("ویتامین د۳") || result.contains("Vitamin D3")
        )
    }

    @Test
    fun generateOfflineSimulation_responseFormat() {
        val gp = AgentProvider.getAgentById("gp")!!
        val symptoms = "تب خفیف"
        
        val result = DiagnosisEngine.generateOfflineSimulation(
            symptoms = symptoms,
            specialist = gp,
            imageType = null
        )
        
        // Verify the response follows the expected format
        assertTrue(
            "Result should contain clinical summary section",
            result.contains("خلاصه بالینی و تریاژ")
        )
        assertTrue(
            "Result should contain commission analysis section",
            result.contains("تحلیل تخصصی کمیسیون")
        )
        assertTrue(
            "Result should contain differential diagnosis section",
            result.contains("تشخیصهای افتراقی") || result.contains("Differential Diagnosis")
        )
        assertTrue(
            "Result should contain prescription section",
            result.contains("نسخه و پروتکل درمانی")
        )
        assertTrue(
            "Result should be properly formatted with separators",
            result.contains("━━")
        )
    }

    @Test
    fun quadrupleDataClass_creation() {
        // Test the Quadruple data class used internally
        val quad = Quadruple("A", "B", "C", "D")
        
        assertEquals("A", quad.first)
        assertEquals("B", quad.second)
        assertEquals("C", quad.third)
        assertEquals("D", quad.fourth)
    }
}

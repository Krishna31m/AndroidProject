package com.krishna.varunaapp.utils

import com.krishna.varunaapp.data.models.ChatResponse
import com.krishna.varunaapp.data.models.Disease

class ResponseGenerator {

    private val disclaimer = "\n\n⚠️ This information is for awareness only. Please consult a healthcare professional for medical advice and proper diagnosis."

    fun generateGreeting(): String {
        return "Hello! I'm your health awareness assistant. I can help you learn about waterborne diseases, their symptoms, prevention, and water safety practices.\n\nHow can I help you today?"
    }

    fun generateDiseaseInfo(disease: Disease): String {
        val response = StringBuilder()
        response.append("📋 **${disease.name}**\n\n")
        response.append("${disease.description}\n\n")

        if (disease.causes.isNotEmpty()) {
            response.append("**Common Causes:**\n")
            disease.causes.forEach { response.append("• $it\n") }
            response.append("\n")
        }

        if (disease.symptoms.isNotEmpty()) {
            response.append("**Typical Symptoms:**\n")
            disease.symptoms.forEach { response.append("• $it\n") }
            response.append("\n")
        }

        if (disease.prevention.isNotEmpty()) {
            response.append("**Prevention Tips:**\n")
            disease.prevention.forEach { response.append("• $it\n") }
        }

        response.append(disclaimer)
        return response.toString()
    }

    fun generateSymptomResponse(symptoms: List<String>, diseases: List<Disease>): ChatResponse {
        val matchedDiseases = diseases.filter { disease ->
            symptoms.any { symptom ->
                disease.symptoms.any { it.contains(symptom, ignoreCase = true) }
            }
        }

        val response = StringBuilder()
        response.append("Based on the symptoms you mentioned (${symptoms.joinToString(", ")}), here are possible waterborne diseases:\n\n")

        if (matchedDiseases.isEmpty()) {
            response.append("I couldn't find specific waterborne diseases matching those symptoms. However, if you're experiencing any concerning symptoms, please consult a healthcare professional.")
            response.append(disclaimer)
            return ChatResponse(response.toString(), showDoctorWarning = true)
        }

        matchedDiseases.forEachIndexed { index, disease ->
            response.append("${index + 1}. **${disease.name}**\n")
            response.append("   ${disease.description}\n\n")
        }

        val requiresDoctor = IntentDetector().requiresDoctorConsultation(symptoms)

        if (requiresDoctor) {
            response.append("\n🚨 **Important:** These symptoms may require medical attention. Please consult a doctor if:\n")
            response.append("• Symptoms are severe or worsening\n")
            response.append("• You notice blood in stool\n")
            response.append("• You have high fever\n")
            response.append("• You're experiencing severe dehydration\n")
        }

        response.append(disclaimer)
        return ChatResponse(
            response.toString(),
            matchedDiseases.firstOrNull(),
            requiresDoctor
        )
    }

    fun generatePreventionInfo(diseases: List<Disease>): String {
        val response = StringBuilder()
        response.append("🛡️ **Prevention of Waterborne Diseases**\n\n")

        val allPrevention = diseases.flatMap { it.prevention }.distinct()

        allPrevention.forEach {
            response.append("• $it\n")
        }

        response.append("\n**General Safety Measures:**\n")
        response.append("• Always drink boiled or filtered water\n")
        response.append("• Wash hands before meals and after using restroom\n")
        response.append("• Eat freshly cooked food\n")
        response.append("• Maintain proper sanitation\n")
        response.append("• Get vaccinated when available\n")

        return response.toString()
    }

    fun generateWaterSafetyInfo(): String {
        return """
            💧 **Safe Water Practices**
            
            **How to Make Water Safe:**
            • Boil water for at least 1 minute (3 minutes at high altitude)
            • Use certified water filters (0.1 micron or smaller)
            • Treat with chlorine tablets as per instructions
            • Use UV water purifiers
            
            **Storage Tips:**
            • Store in clean, covered containers
            • Clean storage containers weekly
            • Don't touch water with hands
            • Use a clean ladle or tap
            
            **What to Avoid:**
            • Drinking from unknown sources
            • Ice made from untreated water
            • Raw vegetables washed in unsafe water
            • Beverages with ice in high-risk areas
            
            ${disclaimer}
        """.trimIndent()
    }

    fun generateHygieneInfo(): String {
        return """
            🧼 **Hygiene Best Practices**
            
            **Hand Washing:**
            • Wash for at least 20 seconds with soap
            • Before eating and cooking
            • After using the toilet
            • After touching garbage
            • After caring for sick persons
            
            **Personal Hygiene:**
            • Keep nails short and clean
            • Bathe daily
            • Wear clean clothes
            • Use clean towels
            
            **Food Hygiene:**
            • Wash vegetables and fruits thoroughly
            • Cook food properly
            • Keep raw and cooked food separate
            • Refrigerate perishables promptly
            
            **Environmental Hygiene:**
            • Keep surroundings clean
            • Dispose waste properly
            • Maintain toilet cleanliness
            • Ensure proper drainage
            
            Remember: Good hygiene is your first defense against waterborne diseases!
        """.trimIndent()
    }

    fun generateEmergencyInfo(): String {
        return """
            🚨 **When to See a Doctor Immediately**
            
            Seek medical help if you experience:
            • Severe dehydration (dry mouth, no urine, dizziness)
            • Blood in stool or vomit
            • High fever above 102°F (39°C)
            • Persistent vomiting (can't keep fluids down)
            • Severe abdominal pain
            • Symptoms lasting more than 3 days
            • Signs of jaundice (yellow skin/eyes)
            • Extreme weakness or confusion
            
            **For Children and Elderly:**
            Be extra cautious as they are more vulnerable to complications.
            
            **Emergency Actions:**
            • Stay hydrated with ORS (oral rehydration solution)
            • Rest and avoid solid food initially
            • Monitor symptoms
            • Visit nearest healthcare facility
            
            ${disclaimer}
        """.trimIndent()
    }

    fun generateUnknownResponse(): String {
        return """
            I'm here to help with information about waterborne diseases. I can assist with:
            
            • Information about specific diseases (cholera, typhoid, etc.)
            • Understanding symptoms
            • Prevention and safety tips
            • Water purification methods
            • Hygiene practices
            • When to consult a doctor
            
            Please ask me anything about waterborne diseases and health!
        """.trimIndent()
    }
}
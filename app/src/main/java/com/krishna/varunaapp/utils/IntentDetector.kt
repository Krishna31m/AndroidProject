package com.krishna.varunaapp.utils

import com.krishna.varunaapp.data.models.IntentType
import com.krishna.varunaapp.data.models.UserIntent

class IntentDetector {

    private val greetings = listOf("hi", "hello", "hey", "good morning", "good evening", "namaste")

    private val symptomKeywords = mapOf(
        "diarrhea" to listOf("diarrhea", "loose motion", "loose stool", "watery stool"),
        "fever" to listOf("fever", "high temperature", "hot body"),
        "vomiting" to listOf("vomiting", "throwing up", "nausea", "puke"),
        "abdominal pain" to listOf("stomach pain", "abdominal pain", "belly ache", "stomach cramps"),
        "dehydration" to listOf("dehydration", "dry mouth", "thirsty", "no urine"),
        "jaundice" to listOf("jaundice", "yellow eyes", "yellow skin"),
        "bloody stool" to listOf("blood in stool", "bloody diarrhea", "red stool"),
        "headache" to listOf("headache", "head pain"),
        "weakness" to listOf("weakness", "tired", "fatigue", "exhausted")
    )

    private val emergencyKeywords = listOf(
        "severe", "emergency", "urgent", "critical", "unbearable",
        "can't breathe", "unconscious", "blood", "high fever"
    )

    private val preventionKeywords = listOf(
        "prevent", "prevention", "avoid", "protect", "safety",
        "safe", "precaution", "how to stay safe"
    )

    private val waterSafetyKeywords = listOf(
        "water", "boiling", "purify", "filter", "clean water",
        "safe water", "drinking water"
    )

    private val hygieneKeywords = listOf(
        "hygiene", "wash hands", "cleanliness", "sanitation"
    )

    fun detectIntent(userMessage: String): UserIntent {
        val normalizedMessage = userMessage.lowercase().trim()

        if (greetings.any { normalizedMessage.contains(it) }) {
            return UserIntent(IntentType.GREETING, 1.0f)
        }

        if (emergencyKeywords.any { normalizedMessage.contains(it) }) {
            val symptoms = extractSymptoms(normalizedMessage)
            return UserIntent(IntentType.EMERGENCY, 0.9f, extractedSymptoms = symptoms)
        }

        if (waterSafetyKeywords.any { normalizedMessage.contains(it) }) {
            return UserIntent(IntentType.WATER_SAFETY, 0.85f)
        }

        if (hygieneKeywords.any { normalizedMessage.contains(it) }) {
            return UserIntent(IntentType.HYGIENE, 0.85f)
        }

        if (preventionKeywords.any { normalizedMessage.contains(it) }) {
            val diseases = extractDiseases(normalizedMessage)
            return UserIntent(IntentType.PREVENTION_QUERY, 0.8f, extractedDiseases = diseases)
        }

        val symptoms = extractSymptoms(normalizedMessage)
        if (symptoms.isNotEmpty()) {
            return UserIntent(IntentType.SYMPTOM_QUERY, 0.8f, extractedSymptoms = symptoms)
        }

        val diseases = extractDiseases(normalizedMessage)
        if (diseases.isNotEmpty()) {
            return UserIntent(IntentType.DISEASE_QUERY, 0.75f, extractedDiseases = diseases)
        }

        return UserIntent(IntentType.UNKNOWN, 0.0f)
    }

    private fun extractSymptoms(message: String): List<String> {
        val found = mutableListOf<String>()
        symptomKeywords.forEach { (symptom, keywords) ->
            if (keywords.any { message.contains(it) }) {
                found.add(symptom)
            }
        }
        return found
    }

    private fun extractDiseases(message: String): List<String> {
        val diseaseNames = listOf(
            "cholera", "typhoid", "dysentery", "hepatitis a", "hepatitis e",
            "hepatitis", "diarrhea", "giardiasis", "giardia"
        )
        return diseaseNames.filter { message.contains(it) }
    }

    fun requiresDoctorConsultation(symptoms: List<String>): Boolean {
        val severesymptoms = listOf("bloody stool", "dehydration", "jaundice", "fever")
        return symptoms.any { it in severesymptoms }
    }
}
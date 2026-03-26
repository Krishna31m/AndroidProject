package com.krishna.varunaapp.data.remote

import android.content.Context
import com.krishna.varunaapp.data.local.DiseaseDao
import com.krishna.varunaapp.data.models.Disease
import com.krishna.varunaapp.data.local.DiseaseEntity
import com.krishna.varunaapp.data.models.FAQ
import com.krishna.varunaapp.data.models.Message
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException

class LocalChatRepository(
    private val context: Context,
    private val diseaseDao: DiseaseDao
) {

    suspend fun fetchDiseases(): Result<List<Disease>> = withContext(Dispatchers.IO) {
        try {
            val jsonString = loadJSONFromAsset()
            val diseases = parseDiseases(jsonString)

            val entities = diseases.map { disease ->
                DiseaseEntity(
                    id = disease.id,
                    name = disease.name,
                    description = disease.description,
                    causes = disease.causes.joinToString("|"),
                    symptoms = disease.symptoms.joinToString("|"),
                    prevention = disease.prevention.joinToString("|"),
                    severity = disease.severity,
                    keywords = disease.keywords.joinToString("|")
                )
            }
            diseaseDao.insertDiseases(entities)

            Result.success(diseases)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCachedDiseases(): List<Disease> = withContext(Dispatchers.IO) {
        diseaseDao.getAllDiseases().map { entity ->
            Disease(
                id = entity.id,
                name = entity.name,
                description = entity.description,
                causes = entity.causes.split("|"),
                symptoms = entity.symptoms.split("|"),
                prevention = entity.prevention.split("|"),
                severity = entity.severity,
                keywords = entity.keywords.split("|")
            )
        }
    }

    suspend fun saveChatMessage(userId: String, message: Message): Result<Unit> = withContext(Dispatchers.IO) {
        Result.success(Unit)
    }

    suspend fun fetchFAQs(): Result<List<FAQ>> = withContext(Dispatchers.IO) {
        try {
            val jsonString = loadJSONFromAsset()
            val faqs = parseFAQs(jsonString)
            Result.success(faqs)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun loadJSONFromAsset(): String {
        return try {
            val inputStream = context.assets.open("water_ai_data.json")
            val size = inputStream.available()
            val buffer = ByteArray(size)
            inputStream.read(buffer)
            inputStream.close()
            String(buffer, Charsets.UTF_8)
        } catch (ex: IOException) {
            ex.printStackTrace()
            throw ex
        }
    }

    private fun parseDiseases(jsonString: String): List<Disease> {
        val diseases = mutableListOf<Disease>()
        val jsonObject = JSONObject(jsonString)
        val diseasesObject = jsonObject.getJSONObject("diseases")

        val keys = diseasesObject.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val diseaseObject = diseasesObject.getJSONObject(key)

            val causes = mutableListOf<String>()
            val causesArray = diseaseObject.getJSONArray("causes")
            for (i in 0 until causesArray.length()) {
                causes.add(causesArray.getString(i))
            }

            val symptoms = mutableListOf<String>()
            val symptomsArray = diseaseObject.getJSONArray("symptoms")
            for (i in 0 until symptomsArray.length()) {
                symptoms.add(symptomsArray.getString(i))
            }

            val prevention = mutableListOf<String>()
            val preventionArray = diseaseObject.getJSONArray("prevention")
            for (i in 0 until preventionArray.length()) {
                prevention.add(preventionArray.getString(i))
            }

            val keywords = mutableListOf<String>()
            val keywordsArray = diseaseObject.getJSONArray("keywords")
            for (i in 0 until keywordsArray.length()) {
                keywords.add(keywordsArray.getString(i))
            }

            val disease = Disease(
                id = key,
                name = diseaseObject.getString("name"),
                description = diseaseObject.getString("description"),
                causes = causes,
                symptoms = symptoms,
                prevention = prevention,
                severity = diseaseObject.getString("severity"),
                keywords = keywords
            )
            diseases.add(disease)
        }

        return diseases
    }

    private fun parseFAQs(jsonString: String): List<FAQ> {
        val faqs = mutableListOf<FAQ>()

        try {
            val jsonObject = JSONObject(jsonString)
            if (jsonObject.has("faqs")) {
                val faqsObject = jsonObject.getJSONObject("faqs")
                val keys = faqsObject.keys()

                while (keys.hasNext()) {
                    val key = keys.next()
                    val faqObject = faqsObject.getJSONObject(key)

                    val faq = FAQ(
                        question = faqObject.getString("question"),
                        answer = faqObject.getString("answer")
                    )
                    faqs.add(faq)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return faqs
    }
}
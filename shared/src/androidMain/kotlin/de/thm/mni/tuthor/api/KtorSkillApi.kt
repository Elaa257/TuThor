package de.thm.mni.tuthor.api

import android.util.Log
import de.thm.mni.tuthor.baseUrl
import de.thm.mni.tuthor.client
import de.thm.mni.tuthor.types.Skill
import io.ktor.client.call.body
import io.ktor.client.request.get

class KtorSkillApi : SkillApi {

    private val path = "$baseUrl/skills"

    override suspend fun getSkills(): List<Skill> {
        return try {
            val response = client.get(path){}

            Log.d("SkillApi", "GET /skills → ${response.status}")
            response.body()
        } catch (e: Exception) {
            Log.e("SkillApi", "Failed to load skills", e)
            emptyList()
        }
    }
}

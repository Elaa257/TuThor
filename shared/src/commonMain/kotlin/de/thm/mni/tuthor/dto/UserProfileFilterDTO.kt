package de.thm.mni.tuthor.dto
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*

@Serializable
@OptIn(ExperimentalSerializationApi::class)
data class UserProfileFilterDTO(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val universities: List<Int>? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val skills: List<Int>? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val modules: List<Int>? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val fieldsOfStudy: List<Int>? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val hourlyRate: Int? = null
) {
    fun toJsonObject(): JsonObject {
        return buildJsonObject {
            universities?.let { put("universities", Json.encodeToJsonElement(it)) }
            skills?.let { put("skills", Json.encodeToJsonElement(it)) }
            modules?.let { put("modules", Json.encodeToJsonElement(it)) }
            fieldsOfStudy?.let { put("fieldsOfStudy", Json.encodeToJsonElement(it)) }
            hourlyRate?.let { put("hourlyRate", JsonPrimitive(it)) }
        }
    }
}

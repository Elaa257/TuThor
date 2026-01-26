package de.thm.mni.tuthor.types

data class User(
    val id : Int,
    val name: String,
    val email: String,
    val fieldOfStudy: FieldOfStudy,
    val university: University,
    val payPerHour: Int?,
    val commonSkills: List<Skill> = emptyList(),
    val modules: List<Module> = emptyList(),
    val profileImageUrl: String? = null
) {
    fun isTuThor(): Boolean {
        return commonSkills.isNotEmpty() || modules.isNotEmpty()|| (payPerHour != null)
    }
}
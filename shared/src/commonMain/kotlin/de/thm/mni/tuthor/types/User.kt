package de.thm.mni.tuthor.types

data class User(
    val id : Int,
    val name: String,
    val fieldOfStudy: String,
    val university: String,
    val stars: Float,
    val numberOfReviews: Int,
    val payPerHour: Int,
    val commonSkills: List<String>,
    val modules: Set<Int>,
    val profileImageUrl: String? = null
) {
    fun isTuThor(): Boolean {
        return true /*TODO remove*/
        //return commonSkills.isNotEmpty() || modules.isNotEmpty() || (payPerHour != null)
    }
}
package de.thm.mni.tuthor.university

import de.thm.mni.tuthor.templates.Service

class UniversityService(
    private val universityRepo : UniversityRepo = UniversityRepo()
) : Service<University, UniversityDTO>(universityRepo, University::toDTO) {

    fun findByName(name: String): UniversityDTO? {
        return universityRepo.findByName(name)?.toDTO()
    }
}

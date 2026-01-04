package de.thm.mni.tuthor.university
import de.thm.mni.tuthor.templates.Controller
import io.ktor.server.routing.*

class UniversityController(route: Route) : Controller<University, UniversityDTO>(route) {
    override val service = UniversityService()
    override val path = "universities"
    override val entityName = "university"


}
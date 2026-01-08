package de.thm.mni.tuthor.templates

class IdNotFoundException(id: Int, name : String = "Entity") : Exception(){
    override val message = "$name with id $id not found"
}
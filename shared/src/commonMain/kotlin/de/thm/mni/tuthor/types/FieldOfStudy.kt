package de.thm.mni.tuthor.types

data class FieldOfStudy (
    override val id: Int,
    override val name: String
) : SelectableItem
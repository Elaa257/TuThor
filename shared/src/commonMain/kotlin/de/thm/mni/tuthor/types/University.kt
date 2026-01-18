package de.thm.mni.tuthor.types

data class University (
    override val id: Int,
    override val name: String
) : SelectableItem
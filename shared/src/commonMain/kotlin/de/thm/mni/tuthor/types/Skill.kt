package de.thm.mni.tuthor.types

data class Skill (
    override val id: Int,
    override val name: String
) : SelectableItem
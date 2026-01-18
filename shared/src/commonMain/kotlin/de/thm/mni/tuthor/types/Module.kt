package de.thm.mni.tuthor.types

data class Module (
    override val id: Int,
    override val name: String
) : SelectableItem
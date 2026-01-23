package de.thm.mni.tuthor.types

import kotlinx.serialization.Serializable

@Serializable
data class Skill (
    override val id: Int,
    override val name: String
) : SelectableItem
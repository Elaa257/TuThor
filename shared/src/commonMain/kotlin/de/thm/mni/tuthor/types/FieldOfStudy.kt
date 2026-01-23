package de.thm.mni.tuthor.types

import kotlinx.serialization.Serializable

@Serializable
data class FieldOfStudy (
    override val id: Int,
    override val name: String
) : SelectableItem
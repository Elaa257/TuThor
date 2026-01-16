package de.thm.mni.tuthor.types

data class MenuItem(
    val label: String,
    val onClick: () -> Unit
)

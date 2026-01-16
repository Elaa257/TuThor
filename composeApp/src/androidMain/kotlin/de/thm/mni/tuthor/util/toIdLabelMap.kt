package de.thm.mni.tuthor.util

import de.thm.mni.tuthor.types.SelectableItem

fun <T : SelectableItem> List<T>.toIdLabelMap(): Map<Int, String> =
    associate { it.id to it.name }

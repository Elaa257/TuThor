package de.thm.mni.tuthor.util

import de.thm.mni.tuthor.types.SelectableItem

fun <T : SelectableItem> toggleItem(
    current: List<T>,
    item: T
): List<T> {
    return if (current.any { it.id == item.id }) {
        current.filterNot { it.id == item.id }
    } else {
        current + item
    }
}

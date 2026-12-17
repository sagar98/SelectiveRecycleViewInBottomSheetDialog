package com.sagar.selectiverecycleviewinbottonsheetdialog.core

import com.sagar.selectiverecycleviewinbottonsheetdialog.model.SelectionListObject

/**
 * Pure Kotlin helpers for filtering and updating selection state, shared across View and Compose modules.
 */
object SelectionFilter {

    fun <T> filterItems(
        items: List<T>,
        query: String,
        labelSelector: (T) -> String
    ): List<T> {
        val trimmedQuery = query.trim()
        if (trimmedQuery.isEmpty()) return items
        return items.filter { labelSelector(it).contains(trimmedQuery, ignoreCase = true) }
    }

    fun filterSelectionObjects(
        items: List<SelectionListObject>,
        query: String
    ): List<SelectionListObject> = filterItems(items, query) { it.value }
}

package com.sagar.selectiverecycleviewinbottonsheetdialog.core

import com.sagar.selectiverecycleviewinbottonsheetdialog.model.SelectionListObject
import org.junit.Assert.assertEquals
import org.junit.Test

class SelectionFilterTest {

    private val sampleItems = listOf(
        SelectionListObject("1", "Pune"),
        SelectionListObject("2", "Bangalore"),
        SelectionListObject("3", "Mumbai"),
        SelectionListObject("4", "Bhubaneswar")
    )

    @Test
    fun filterSelectionObjects_blankQuery_returnsAllItems() {
        val result = SelectionFilter.filterSelectionObjects(sampleItems, "   ")
        assertEquals(sampleItems, result)
    }

    @Test
    fun filterSelectionObjects_caseInsensitiveMatch_returnsMatchingItems() {
        val result = SelectionFilter.filterSelectionObjects(sampleItems, "bang")
        assertEquals(listOf(sampleItems[1]), result)
    }

    @Test
    fun filterSelectionObjects_noMatch_returnsEmptyList() {
        val result = SelectionFilter.filterSelectionObjects(sampleItems, "xyz")
        assertEquals(emptyList<SelectionListObject>(), result)
    }
}

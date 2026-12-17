package com.sagar.selectiverecycleviewinbottonsheetdialog.compose

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sagar.selectiverecycleviewinbottonsheetdialog.core.SelectionFilter
import com.sagar.selectiverecycleviewinbottonsheetdialog.model.SelectionListObject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/**
 * Material 3 Compose ModalBottomSheet displaying a searchable, single- or multi-selectable list
 * backed by [SelectionListObject] items.
 *
 * Temporary selection edits inside the sheet are discarded on dismiss/cancel and only committed
 * when the user taps [applyButtonText].
 *
 * @param visible Controls whether the bottom sheet is currently shown.
 * @param title Title displayed in the sheet header.
 * @param items List of [SelectionListObject] items to display.
 * @param onDismiss Called when the sheet is dismissed (via scrim, back, close icon, or cancel button).
 * @param onApply Called when the user confirms selection, returning a new list with updated [SelectionListObject.isSelected] flags.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectiveBottomSheet(
    visible: Boolean,
    title: String,
    items: List<SelectionListObject>,
    onDismiss: () -> Unit,
    onApply: (updatedItems: List<SelectionListObject>) -> Unit,
    modifier: Modifier = Modifier,
    isMultiSelectAllowed: Boolean = false,
    showSearch: Boolean = false,
    searchHint: String = "Search here",
    showCountText: Boolean = false,
    showDragHandle: Boolean = true,
    applyButtonText: String = "Apply",
    cancelButtonText: String = "Close",
    emptyListText: String = "No options available",
    emptySearchText: String = "No match found",
    searchDebounceMillis: Long = 200L,
    sheetState: SheetState? = null
) {
    if (!visible) return

    val initialSelectedIds = remember(items) {
        buildSet {
            for (i in items.indices) {
                val item = items[i]
                if (item.isSelected) add(item.id)
            }
        }
    }

    SelectiveBottomSheet(
        visible = visible,
        title = title,
        items = items,
        selectedIds = initialSelectedIds,
        itemId = { it.id },
        itemLabel = { it.value },
        onDismiss = onDismiss,
        onApply = { selectedItems ->
            val selectedIdSet = selectedItems.mapTo(HashSet()) { it.id }
            val updated = items.map { item ->
                val selected = item.id in selectedIdSet
                item.copy(isSelected = selected, isNewlySelected = selected)
            }
            onApply(updated)
        },
        modifier = modifier,
        isMultiSelectAllowed = isMultiSelectAllowed,
        showSearch = showSearch,
        searchHint = searchHint,
        showCountText = showCountText,
        showDragHandle = showDragHandle,
        applyButtonText = applyButtonText,
        cancelButtonText = cancelButtonText,
        emptyListText = emptyListText,
        emptySearchText = emptySearchText,
        searchDebounceMillis = searchDebounceMillis,
        sheetState = sheetState
    )
}

/**
 * Generic Material 3 Compose ModalBottomSheet displaying a searchable, single- or multi-selectable list
 * of arbitrary [T] items without requiring [SelectionListObject] wrappers.
 *
 * Temporary selection edits inside the sheet are discarded on dismiss/cancel and only committed
 * when the user taps [applyButtonText].
 *
 * @param visible Controls whether the bottom sheet is currently shown.
 * @param title Title displayed in the sheet header.
 * @param items List of items to display.
 * @param selectedIds Set of item IDs (matching [itemId]) currently selected before opening the sheet.
 * @param itemId Stable unique key extractor for each item.
 * @param itemLabel Display text extractor for each item.
 * @param onDismiss Called when the sheet is dismissed.
 * @param onApply Called with the list of confirmed selected items when the user taps [applyButtonText].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> SelectiveBottomSheet(
    visible: Boolean,
    title: String,
    items: List<T>,
    selectedIds: Set<Any>,
    itemId: (T) -> Any,
    itemLabel: (T) -> String,
    onDismiss: () -> Unit,
    onApply: (selectedItems: List<T>) -> Unit,
    modifier: Modifier = Modifier,
    isMultiSelectAllowed: Boolean = false,
    showSearch: Boolean = false,
    searchHint: String = "Search here",
    showCountText: Boolean = false,
    showDragHandle: Boolean = true,
    applyButtonText: String = "Apply",
    cancelButtonText: String = "Close",
    emptyListText: String = "No options available",
    emptySearchText: String = "No match found",
    searchDebounceMillis: Long = 200L,
    sheetState: SheetState? = null
) {
    if (!visible) return

    val resolvedSheetState = sheetState ?: rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(
            SheetValue.Hidden,
            SheetValue.PartiallyExpanded,
            SheetValue.Expanded
        )
    )
    val scope = rememberCoroutineScope()
    val animateAndDismiss: () -> Unit = {
        if (resolvedSheetState.targetValue != SheetValue.Hidden) {
            scope.launch {
                resolvedSheetState.hide()
            }.invokeOnCompletion {
                if (!resolvedSheetState.isVisible) {
                    onDismiss()
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = resolvedSheetState,
        dragHandle = if (showDragHandle) {
            { SelectiveDragHandle() }
        } else {
            null
        },
        properties = ModalBottomSheetProperties(shouldDismissOnBackPress = false),
        modifier = modifier
    ) {
        SheetBackHandler(
            sheetState = resolvedSheetState,
            onBack = animateAndDismiss
        )

        SelectiveBottomSheetContent(
            title = title,
            items = items,
            initialSelectedIds = selectedIds,
            itemId = itemId,
            itemLabel = itemLabel,
            onDismiss = animateAndDismiss,
            onApply = onApply,
            isMultiSelectAllowed = isMultiSelectAllowed,
            showSearch = showSearch,
            searchHint = searchHint,
            showCountText = showCountText,
            applyButtonText = applyButtonText,
            cancelButtonText = cancelButtonText,
            emptyListText = emptyListText,
            emptySearchText = emptySearchText,
            searchDebounceMillis = searchDebounceMillis,
            topContentPadding = if (showDragHandle) 0.dp else 12.dp
        )
    }

    if (resolvedSheetState.hasExpandedState) {
        LaunchedEffect(resolvedSheetState) {
            if (resolvedSheetState.currentValue == SheetValue.Hidden) {
                resolvedSheetState.expand()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SheetBackHandler(
    sheetState: SheetState,
    onBack: () -> Unit
) {
    val isBackEnabled by remember(sheetState) {
        computedStateOf { sheetState.targetValue != SheetValue.Hidden }
    }
    BackHandler(enabled = isBackEnabled, onBack = onBack)
}

@Composable
private fun SelectiveDragHandle() {
    Surface(
        modifier = Modifier
            .padding(top = 16.dp, bottom = 8.dp)
            .semantics { contentDescription = "Drag handle" },
        color = MaterialTheme.colorScheme.outline,
        shape = CircleShape
    ) {
        Box(modifier = Modifier.size(width = 36.dp, height = 4.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TooltipIconButton(
    tooltipText: String,
    iconResId: Int,
    onClick: () -> Unit,
    enabled: Boolean = true,
    contentDescription: String = tooltipText
) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
            positioning = TooltipAnchorPosition.Above
        ),
        tooltip = {
            PlainTooltip {
                Text(text = tooltipText)
            }
        },
        state = rememberTooltipState(),
        enableUserInput = enabled
    ) {
        IconButton(
            onClick = onClick,
            enabled = enabled
        ) {
            Icon(
                painter = painterResource(iconResId),
                contentDescription = contentDescription
            )
        }
    }
}

/**
 * Reusable inner content of [SelectiveBottomSheet], exposed for custom containers or Compose Previews.
 */
@Composable
fun <T> SelectiveBottomSheetContent(
    title: String,
    items: List<T>,
    initialSelectedIds: Set<Any>,
    itemId: (T) -> Any,
    itemLabel: (T) -> String,
    onDismiss: () -> Unit,
    onApply: (selectedItems: List<T>) -> Unit,
    modifier: Modifier = Modifier,
    isMultiSelectAllowed: Boolean = false,
    showSearch: Boolean = false,
    searchHint: String = "Search here",
    showCountText: Boolean = false,
    applyButtonText: String = "Apply",
    cancelButtonText: String = "Close",
    emptyListText: String = "No options available",
    emptySearchText: String = "No match found",
    searchDebounceMillis: Long = 200L,
    topContentPadding: Dp = 0.dp
) {
    var tempSelectedIds by remember(items, initialSelectedIds) {
        mutableStateOf(initialSelectedIds)
    }
    var searchQuery by remember { mutableStateOf("") }
    var debouncedQuery by remember { mutableStateOf("") }

    if (showSearch && items.isNotEmpty()) {
        LaunchedEffect(searchDebounceMillis) {
            snapshotFlow { searchQuery }
                .collectLatest { query ->
                    if (query.isEmpty() || searchDebounceMillis <= 0L) {
                        debouncedQuery = query
                    } else {
                        delay(searchDebounceMillis)
                        debouncedQuery = query
                    }
                }
        }
    }

    val filteredItems = if (!showSearch) {
        items
    } else {
        remember(items, debouncedQuery) {
            SelectionFilter.filterItems(items, debouncedQuery, itemLabel)
        }
    }

    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = topContentPadding)
            .imePadding()
    ) {
        // Header row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TooltipIconButton(
                tooltipText = "Close",
                contentDescription = "Dismiss",
                iconResId = R.drawable.srb_compose_ic_close_24,
                onClick = onDismiss
            )

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            )

            if (showCountText) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.padding(end = 4.dp)
                ) {
                    Text(
                        text = items.size.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            TooltipIconButton(
                tooltipText = "Clear all",
                iconResId = R.drawable.srb_compose_ic_clear_all_24,
                enabled = items.isNotEmpty(),
                onClick = { tempSelectedIds = emptySet() }
            )

            TooltipIconButton(
                tooltipText = "Select all",
                iconResId = R.drawable.srb_compose_ic_select_all_24,
                enabled = isMultiSelectAllowed && items.isNotEmpty(),
                onClick = {
                    if (isMultiSelectAllowed) {
                        tempSelectedIds = items.mapTo(HashSet()) { itemId(it) }
                    }
                }
            )
        }

        // Search bar
        if (showSearch && items.isNotEmpty()) {
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = searchHint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.srb_compose_ic_search_24),
                        contentDescription = "Search"
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                painter = painterResource(R.drawable.srb_compose_ic_close_24),
                                contentDescription = "Clear search"
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(32.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 4.dp, bottom = 12.dp)
            )
        }

        // List / Empty states
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
        ) {
            when {
                items.isEmpty() -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 54.dp, horizontal = 24.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.srb_compose_ic_data_object_24),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = emptyListText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                filteredItems.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.srb_compose_ic_search_24),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = emptySearchText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                else -> {
                    val listState = rememberLazyListState()
                    val itemTextStyle = MaterialTheme.typography.bodyLarge
                    val itemTextColor = MaterialTheme.colorScheme.onSurface
                    val itemDividerColor = MaterialTheme.colorScheme.outlineVariant
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalFadingEdge(listState = listState)
                    ) {
                        itemsIndexed(
                            items = filteredItems,
                            key = { _, item -> itemId(item) },
                            contentType = { _, _ -> if (isMultiSelectAllowed) 1 else 0 }
                        ) { index, item ->
                            val id = itemId(item)
                            val label = itemLabel(item)
                            val showDivider = index < filteredItems.lastIndex

                            if (isMultiSelectAllowed) {
                                MultiSelectListItem(
                                    label = label,
                                    checkedProvider = { id in tempSelectedIds },
                                    showDivider = showDivider,
                                    textStyle = itemTextStyle,
                                    textColor = itemTextColor,
                                    dividerColor = itemDividerColor,
                                    onCheckedChange = { checked ->
                                        tempSelectedIds = if (checked) {
                                            tempSelectedIds + id
                                        } else {
                                            tempSelectedIds - id
                                        }
                                    }
                                )
                            } else {
                                SingleSelectListItem(
                                    label = label,
                                    selectedProvider = { id in tempSelectedIds },
                                    showDivider = showDivider,
                                    textStyle = itemTextStyle,
                                    textColor = itemTextColor,
                                    dividerColor = itemDividerColor,
                                    onClick = {
                                        tempSelectedIds = setOf(id)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom actions
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.widthIn(min = 120.dp)
            ) {
                Text(text = cancelButtonText)
            }

            Button(
                onClick = {
                    val selectedItems = items.filter { itemId(it) in tempSelectedIds }
                    onApply(selectedItems)
                    onDismiss()
                },
                modifier = Modifier.widthIn(min = 120.dp)
            ) {
                Text(text = applyButtonText)
            }
        }
    }
}

private fun Modifier.verticalFadingEdge(
    listState: LazyListState,
    edgeHeight: Dp = 24.dp
): Modifier = this
    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .then(VerticalFadingEdgeElement(listState = listState, edgeHeight = edgeHeight))

private data class VerticalFadingEdgeElement(
    val listState: LazyListState,
    val edgeHeight: Dp
) : ModifierNodeElement<VerticalFadingEdgeNode>() {
    override fun create(): VerticalFadingEdgeNode =
        VerticalFadingEdgeNode(listState = listState, edgeHeight = edgeHeight)

    override fun update(node: VerticalFadingEdgeNode) {
        node.updateParams(listState = listState, edgeHeight = edgeHeight)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "verticalFadingEdge"
        properties["listState"] = listState
        properties["edgeHeight"] = edgeHeight
    }
}

private class VerticalFadingEdgeNode(
    private var listState: LazyListState,
    private var edgeHeight: Dp
) : DrawModifierNode, Modifier.Node() {

    private val topAlpha = Animatable(if (listState.canScrollBackward) 1f else 0f)
    private val bottomAlpha = Animatable(if (listState.canScrollForward) 1f else 0f)
    private var observationJob: Job? = null

    private var cachedHeight: Float = -1f
    private var cachedFadePx: Float = -1f
    private var topBrush: Brush? = null
    private var bottomBrush: Brush? = null

    override fun onAttach() {
        startObserving()
    }

    override fun onReset() {
        observationJob?.cancel()
        observationJob = null
    }

    override fun onDetach() {
        observationJob?.cancel()
        observationJob = null
    }

    fun updateParams(listState: LazyListState, edgeHeight: Dp) {
        val stateChanged = this.listState !== listState
        val edgeChanged = this.edgeHeight != edgeHeight
        this.listState = listState
        this.edgeHeight = edgeHeight
        if (edgeChanged) {
            cachedHeight = -1f
            cachedFadePx = -1f
        }
        if (stateChanged && isAttached) {
            startObserving()
        }
    }

    private fun startObserving() {
        observationJob?.cancel()
        observationJob = coroutineScope.launch {
            launch {
                snapshotFlow { listState.canScrollBackward }
                    .distinctUntilChanged()
                    .collectLatest { canScroll ->
                        val target = if (canScroll) 1f else 0f
                        if (topAlpha.value != target) {
                            topAlpha.animateTo(target)
                        }
                    }
            }
            launch {
                snapshotFlow { listState.canScrollForward }
                    .distinctUntilChanged()
                    .collectLatest { canScroll ->
                        val target = if (canScroll) 1f else 0f
                        if (bottomAlpha.value != target) {
                            bottomAlpha.animateTo(target)
                        }
                    }
            }
        }
    }

    private fun ensureBrushes(height: Float, fadePx: Float) {
        if (height == cachedHeight && fadePx == cachedFadePx && topBrush != null && bottomBrush != null) {
            return
        }
        cachedHeight = height
        cachedFadePx = fadePx
        topBrush = Brush.verticalGradient(
            colors = TopFadeColors,
            startY = 0f,
            endY = fadePx
        )
        bottomBrush = Brush.verticalGradient(
            colors = BottomFadeColors,
            startY = height - fadePx,
            endY = height
        )
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        val height = size.height
        if (height <= 0f) return
        val fadePx = minOf(edgeHeight.toPx(), height / 2f)
        if (fadePx <= 0f) return

        val topA = topAlpha.value
        val bottomA = bottomAlpha.value
        if (topA <= 0f && bottomA <= 0f) return

        ensureBrushes(height, fadePx)

        if (topA > 0f) {
            topBrush?.let { brush ->
                drawRect(
                    brush = brush,
                    alpha = topA,
                    size = Size(size.width, fadePx),
                    blendMode = BlendMode.DstOut
                )
            }
        }
        if (bottomA > 0f) {
            bottomBrush?.let { brush ->
                val startY = height - fadePx
                drawRect(
                    brush = brush,
                    alpha = bottomA,
                    topLeft = Offset(0f, startY),
                    size = Size(size.width, fadePx),
                    blendMode = BlendMode.DstOut
                )
            }
        }
    }

    private companion object {
        val TopFadeColors = listOf(Color.Black, Color.Transparent)
        val BottomFadeColors = listOf(Color.Transparent, Color.Black)
    }
}

@Preview(showBackground = true)
@Composable
private fun SelectiveBottomSheetMultiSelectPreview() {
    val sampleItems = listOf(
        SelectionListObject("1", "Pune", isSelected = true),
        SelectionListObject("2", "Bangalore", isSelected = false),
        SelectionListObject("3", "Mumbai", isSelected = true),
        SelectionListObject("4", "Hyderabad", isSelected = false)
    )
    MaterialTheme {
        Surface {
            SelectiveBottomSheetContent(
                title = "Select Cities",
                items = sampleItems,
                initialSelectedIds = setOf("1", "3"),
                itemId = { it.id },
                itemLabel = { it.value },
                onDismiss = {},
                onApply = {},
                isMultiSelectAllowed = true,
                showSearch = true,
                showCountText = true
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SelectiveBottomSheetSingleSelectPreview() {
    val sampleItems = listOf(
        SelectionListObject("1", "Developer", isSelected = true),
        SelectionListObject("2", "Team Lead", isSelected = false),
        SelectionListObject("3", "Project Manager", isSelected = false)
    )
    MaterialTheme {
        Surface {
            SelectiveBottomSheetContent(
                title = "Select Role",
                items = sampleItems,
                initialSelectedIds = setOf("1"),
                itemId = { it.id },
                itemLabel = { it.value },
                onDismiss = {},
                onApply = {},
                isMultiSelectAllowed = false,
                showSearch = false,
                showCountText = false
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SelectiveBottomSheetEmptyPreview() {
    MaterialTheme {
        Surface {
            SelectiveBottomSheetContent<SelectionListObject>(
                title = "List Title",
                items = emptyList(),
                initialSelectedIds = emptySet(),
                itemId = { it.id },
                itemLabel = { it.value },
                onDismiss = {},
                onApply = {},
                isMultiSelectAllowed = true
            )
        }
    }
}

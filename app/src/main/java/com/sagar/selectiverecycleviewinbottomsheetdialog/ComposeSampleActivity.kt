package com.sagar.selectiverecycleviewinbottomsheetdialog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sagar.selectiverecycleviewinbottonsheetdialog.compose.SelectiveBottomSheet
import com.sagar.selectiverecycleviewinbottonsheetdialog.model.SelectionListObject

private data class SampleTopic(
    val code: String,
    val label: String
)

class ComposeSampleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            SampleComposeTheme {
                ComposeSampleScreen(onNavigateBack = { finish() })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ComposeSampleScreen(
    onNavigateBack: () -> Unit
) {
    var roleItems by remember {
        mutableStateOf(DataList.roleList.map { it.copy(isSelected = false, isNewlySelected = false) })
    }
    var cityItems by remember {
        mutableStateOf(DataList.cityList.map { it.copy(isSelected = false, isNewlySelected = false) })
    }
    val emptyItems = remember { emptyList<SelectionListObject>() }

    val topics = remember {
        listOf(
            SampleTopic("kotlin", "Kotlin"),
            SampleTopic("compose", "Jetpack Compose"),
            SampleTopic("m3", "Material 3"),
            SampleTopic("coroutines", "Coroutines"),
            SampleTopic("xml", "XML Views Interop")
        )
    }
    var selectedTopicIds by remember { mutableStateOf<Set<Any>>(setOf("compose")) }

    var showRoleSheet by remember { mutableStateOf(false) }
    var showCitySheet by remember { mutableStateOf(false) }
    var showTopicSheet by remember { mutableStateOf(false) }
    var showEmptySheet by remember { mutableStateOf(false) }

    val selectedRoleText = remember(roleItems) {
        roleItems.firstOrNull { it.isSelected }?.value ?: "-"
    }
    val selectedCitiesText = remember(cityItems) {
        cityItems.filter { it.isSelected }.joinToString(", ") { it.value }.ifBlank { "-" }
    }
    val selectedTopicsText = remember(topics, selectedTopicIds) {
        topics.filter { it.code in selectedTopicIds }.joinToString(", ") { it.label }.ifBlank { "-" }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Compose BottomSheet Demo") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back_24),
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Description",
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = "This screen demonstrates the Compose artifact (:compose) using Material 3 ModalBottomSheet with single-select, multi-select, debounced search, generic model support, and empty state.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

            Text(
                text = "Examples",
                style = MaterialTheme.typography.bodyLarge
            )

            DemoActionCard(
                title = "Single select item case",
                buttonText = "Select Role",
                selectedSummary = selectedRoleText,
                onButtonClick = { showRoleSheet = true }
            )

            DemoActionCard(
                title = "Multi select items case",
                buttonText = "Select Cities",
                selectedSummary = selectedCitiesText,
                onButtonClick = { showCitySheet = true }
            )

            DemoActionCard(
                title = "Generic model case (no wrapper)",
                buttonText = "Select Topics",
                selectedSummary = selectedTopicsText,
                onButtonClick = { showTopicSheet = true }
            )

            DemoActionCard(
                title = "Empty list case",
                buttonText = "Empty List",
                selectedSummary = null,
                onButtonClick = { showEmptySheet = true }
            )
        }
    }

    SelectiveBottomSheet(
        visible = showRoleSheet,
        title = "Select Role",
        items = roleItems,
        isMultiSelectAllowed = false,
        showSearch = false,
        searchHint = "Search Role",
        showDragHandle = false,
        onDismiss = { showRoleSheet = false },
        onApply = { updated -> roleItems = updated }
    )

    SelectiveBottomSheet(
        visible = showCitySheet,
        title = "Select Cities",
        items = cityItems,
        isMultiSelectAllowed = true,
        showSearch = true,
        showCountText = true,
        onDismiss = { showCitySheet = false },
        onApply = { updated -> cityItems = updated }
    )

    SelectiveBottomSheet(
        visible = showTopicSheet,
        title = "Select Topics",
        items = topics,
        selectedIds = selectedTopicIds,
        itemId = { it.code },
        itemLabel = { it.label },
        isMultiSelectAllowed = true,
        showSearch = true,
        showCountText = true,
        onDismiss = { showTopicSheet = false },
        onApply = { confirmed ->
            selectedTopicIds = confirmed.mapTo(HashSet()) { it.code }
        }
    )

    SelectiveBottomSheet(
        visible = showEmptySheet,
        title = "List Title",
        items = emptyItems,
        isMultiSelectAllowed = true,
        onDismiss = { showEmptySheet = false },
        onApply = {}
    )
}

@Composable
private fun DemoActionCard(
    title: String,
    buttonText: String,
    selectedSummary: String?,
    onButtonClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Button(
                    onClick = onButtonClick,
                    modifier = Modifier.widthIn(min = 148.dp)
                ) {
                    Text(text = buttonText)
                }
            }
            if (selectedSummary != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Selected values:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = selectedSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ComposeSampleScreenPreview() {
    MaterialTheme {
        ComposeSampleScreen(onNavigateBack = {})
    }
}

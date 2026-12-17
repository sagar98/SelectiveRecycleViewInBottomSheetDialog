<h1 align="center">Selective RecyclerView in BottomSheetDialog</h1>
<p align="center">Material 3 BottomSheet with single/multi select list, debounced search, and support for both XML Views and Jetpack Compose</p>

[![github-readme-hero-image.jpg](https://i.postimg.cc/rmgk9WZm/github-readme-hero-image.jpg)](https://postimg.cc/2bqMkqDR)

## Features

- **Single or multiple selection**
- **Debounced search** and empty states (empty list & no search matches)
- **Select all / Clear all**
- **Separate View & Compose artifacts** so XML-only apps do not pull in Compose dependencies (and vice versa)
- **Generic model support in Compose** (`SelectiveBottomSheet<T>`) as well as shared `SelectionListObject`

## Modules

| Module | Artifact | Description | minSdk |
| --- | --- | --- | --- |
| `:SelectiveRecycleViewInBottonSheetDialog` | View / XML | `BottomSheetDialogFragment` + `RecyclerView` implementation (zero Compose dependencies) | 23 |
| `:compose` | Jetpack Compose | Material 3 `ModalBottomSheet` + `LazyColumn` composables (zero `RecyclerView` / XML View dependencies) | 24 |
| `:core` | Core | Shared `SelectionListObject` model and pure Kotlin filtering helpers (included transitively) | 21 |

## Installation (JitPack)

Add JitPack to your `settings.gradle` (or root `build.gradle`):

```gradle
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url 'https://jitpack.io' }
    }
}
```

Then add **only** the artifact(s) your app needs:

### For Jetpack Compose projects

```gradle
implementation 'com.github.sagar98.SelectiveRecycleViewInBottomSheetDialog:compose:<latest-tag>'
```

### For XML / View projects

```gradle
implementation 'com.github.sagar98.SelectiveRecycleViewInBottomSheetDialog:SelectiveRecycleViewInBottonSheetDialog:<latest-tag>'
```

> **Note for existing 1.x users:** If you upgrade from a single-module 1.x release to a multi-module 2.x release on JitPack, update the dependency coordinate to include the artifact name (`com.github.sagar98.SelectiveRecycleViewInBottomSheetDialog:SelectiveRecycleViewInBottonSheetDialog:<latest-tag>`). Your existing Kotlin/Java code (`CustomBottomSheetDialogFragment`, `CustomBottomSheetDialogLambdaFragment`, `SelectionListObject`, and XML styles) remains 100% source-compatible.

---

## Quick start: Jetpack Compose

### Option 1: Using `SelectionListObject`

```kotlin
var items by remember {
    mutableStateOf(
        listOf(
            SelectionListObject(id = "1", value = "Option A"),
            SelectionListObject(id = "2", value = "Option B", isSelected = true)
        )
    )
}
var showSheet by remember { mutableStateOf(false) }

SelectiveBottomSheet(
    visible = showSheet,
    title = "Filter",
    items = items,
    isMultiSelectAllowed = true,
    showSearch = true,
    searchHint = "Search options",
    showCountText = true,
    showDragHandle = true,
    onDismiss = { showSheet = false },
    onApply = { updatedItems ->
        items = updatedItems
        val selected = updatedItems.filter { it.isSelected }
        // use selections
    }
)
```

### Option 2: Using your own model (`SelectiveBottomSheet<T>`)

```kotlin
data class City(val code: String, val name: String)

var selectedCityCodes by remember { mutableStateOf<Set<Any>>(emptySet()) }
var showSheet by remember { mutableStateOf(false) }

SelectiveBottomSheet(
    visible = showSheet,
    title = "Select Cities",
    items = cities,
    selectedIds = selectedCityCodes,
    itemId = { it.code },
    itemLabel = { it.name },
    isMultiSelectAllowed = true,
    showSearch = true,
    onDismiss = { showSheet = false },
    onApply = { selectedCities ->
        selectedCityCodes = selectedCities.mapTo(HashSet()) { it.code }
    }
)
```

---

## Quick start: XML / Views

Define your list using `SelectionListObject`:

```kotlin
val items = arrayListOf(
    SelectionListObject(id = "1", value = "Option A"),
    SelectionListObject(id = "2", value = "Option B", isSelected = true)
)
```

### Option A: Interface callback

Implement `CustomBottomSheetDialogInterface` and show the fragment:

```kotlin
class MainActivity : AppCompatActivity(), CustomBottomSheetDialogInterface {

    override fun onCustomBottomSheetSelection(type: String) { // here type is the "title" string provided as constructor parameter
        when (type) {
            "Case A" -> {
                val selected = items.filter { it.isSelected }
                // use selections
            }
            "Case B" -> {
                val selected = items.filter { it.isSelected }
                // use selections
            }
        }
    }

    fun openSheet() {
        CustomBottomSheetDialogFragment.safeShow(
            supportFragmentManager,
            CustomBottomSheetDialogFragment.TAG,
            CustomBottomSheetDialogFragment(
                listenerContext = this,
                title = "Filter",
                selectionList = items,
                isMultiSelectAllowed = true,
                showSearch = true,
                searchHint = "Search options",
                showDragHandle = true
            )
        )
    }
}
```

### Option B: Lambda callback

```kotlin
CustomBottomSheetDialogLambdaFragment.safeShow(
    supportFragmentManager,
    "FilterSheet",
    CustomBottomSheetDialogLambdaFragment(
        title = "Filter",
        selectionList = items,
        isMultiSelectAllowed = true,
        showSearch = true,
        searchHint = "Search options",
        showDragHandle = true
    ) {
        val selected = items.filter { it.isSelected }
    }
)
```

## Try the sample app (recommended)

The repository includes a sample app in the `app` module with a home chooser (`HomeActivity`) that lets you open either implementation:
- **XML / View demo** (`MainActivity`) with single/multi select, debounced search, select all/clear all, callbacks, and empty state.
- **Jetpack Compose demo** (`ComposeSampleActivity`) showing `SelectiveBottomSheet` with `SelectionListObject`, generic models, and Material 3 dynamic theming.

- **Run in Android Studio**
  - Open the project in Android Studio.
  - Select the `app` run configuration.
  - Click Run ▶ to install the sample app on a device/emulator.

- **Command line**
  - Build and install directly:
    - macOS/Linux: `./gradlew :app:installDebug`
    - Windows: `gradlew.bat :app:installDebug`
  - Or build the APK and install with ADB:
    - `./gradlew :app:assembleDebug`
    - `adb install -r app/build/outputs/apk/debug/app-debug.apk`

## Theming

- **View module**: Uses Material 3 components and inherits colors/typography from the host app's Material 3 theme; supports dark theme.
- **Compose module**: Uses Compose Material 3 (`MaterialTheme.colorScheme` / `MaterialTheme.typography`) and adapts automatically to light, dark, and dynamic color schemes.

## ProGuard/R8

No additional keep rules required.

## Compatibility

- `compileSdk` 37.1, Java/Kotlin 17, AndroidX
- View artifact (`:SelectiveRecycleViewInBottonSheetDialog`): `minSdk` 23
- Compose artifact (`:compose`): `minSdk` 24
- Core artifact (`:core`): `minSdk` 21

## License

Apache-2.0. See `LICENSE`.

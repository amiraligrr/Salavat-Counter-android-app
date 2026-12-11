package ir.amiraligrr.salavatcounter.ui.library

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ir.amiraligrr.salavatcounter.AppContainer
import ir.amiraligrr.salavatcounter.R
import ir.amiraligrr.salavatcounter.core.localizedNumber
import ir.amiraligrr.salavatcounter.core.parseLocalizedInt
import ir.amiraligrr.salavatcounter.domain.model.Dhikr
import ir.amiraligrr.salavatcounter.ui.components.ConfirmDialog
import ir.amiraligrr.salavatcounter.ui.components.DhikrMonogram
import ir.amiraligrr.salavatcounter.ui.components.EmptyState
import ir.amiraligrr.salavatcounter.ui.components.PageHeader
import ir.amiraligrr.salavatcounter.ui.components.SalavatBackdrop
import ir.amiraligrr.salavatcounter.ui.components.SalavatCard
import ir.amiraligrr.salavatcounter.ui.components.SimpleRowDivider
import ir.amiraligrr.salavatcounter.ui.theme.Amiri
import ir.amiraligrr.salavatcounter.ui.theme.LocalSalavatColors
import ir.amiraligrr.salavatcounter.ui.theme.Spacing

@Composable
fun DhikrLibraryScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onDhikrSelected: () -> Unit,
) {
    val viewModel: DhikrLibraryViewModel = viewModel(
        factory = DhikrLibraryViewModel.factory(container),
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val persian = LocalConfiguration.current.locales[0].language == "fa"
    val snackbar = remember { SnackbarHostState() }
    var editorTarget by remember { mutableStateOf<Dhikr?>(null) }
    var editorOpen by rememberSaveable { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<Dhikr?>(null) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                LibraryEvent.SAVED -> {
                    editorOpen = false
                    editorTarget = null
                    snackbar.showSnackbar(context.getString(R.string.library_saved))
                }
                LibraryEvent.DELETED -> {
                    snackbar.showSnackbar(context.getString(R.string.library_deleted))
                }
                LibraryEvent.ERROR -> {
                    snackbar.showSnackbar(context.getString(R.string.error_generic))
                }
            }
        }
    }

    SalavatBackdrop {
        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = LocalSalavatColors.current.gold)
            }
        } else {
            Box(Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 32.dp),
                ) {
                    item {
                        PageHeader(
                            title = stringResource(R.string.library_title),
                            subtitle = stringResource(R.string.library_subtitle),
                            onBack = onBack,
                            actions = {
                                Surface(
                                    onClick = {
                                        editorTarget = null
                                        editorOpen = true
                                    },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary,
                                ) {
                                    Box(
                                        modifier = Modifier.size(44.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = stringResource(R.string.library_add),
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                        )
                                    }
                                }
                            },
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = state.query,
                            onValueChange = viewModel::setQuery,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp),
                            placeholder = { Text(stringResource(R.string.library_search_hint)) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Search, contentDescription = null)
                            },
                            trailingIcon = if (state.query.isNotBlank()) {
                                {
                                    IconButton(onClick = { viewModel.setQuery("") }) {
                                        Icon(
                                            Icons.Rounded.Close,
                                            contentDescription = stringResource(R.string.nav_close),
                                        )
                                    }
                                }
                            } else {
                                null
                            },
                            singleLine = true,
                            shape = CircleShape,
                        )
                    }
                    item { Spacer(Modifier.height(8.dp)) }

                    if (state.isEmptySearch) {
                        item {
                            EmptyState(
                                title = stringResource(R.string.library_no_results),
                                body = stringResource(R.string.library_no_results_body),
                                icon = Icons.Rounded.Search,
                            )
                        }
                    } else {
                        if (state.filteredBuiltIn.isNotEmpty()) {
                            item {
                                SectionLabel(
                                    text = stringResource(R.string.library_builtin_title),
                                    count = state.filteredBuiltIn.size,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                                )
                            }
                            items(state.filteredBuiltIn, key = { it.dhikr.id }) { item ->
                                LibraryDhikrCard(
                                    item = item,
                                    selected = item.dhikr.id == state.selectedId,
                                    persian = persian,
                                    onSelect = {
                                        viewModel.select(item.dhikr.id)
                                        onDhikrSelected()
                                    },
                                    onEdit = null,
                                    onDelete = null,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp),
                                )
                            }
                        }
                        if (state.filteredCustom.isNotEmpty()) {
                            item {
                                SectionLabel(
                                    text = stringResource(R.string.library_personal_title),
                                    count = state.filteredCustom.size,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                                )
                            }
                            items(state.filteredCustom, key = { it.dhikr.id }) { item ->
                                LibraryDhikrCard(
                                    item = item,
                                    selected = item.dhikr.id == state.selectedId,
                                    persian = persian,
                                    onSelect = {
                                        viewModel.select(item.dhikr.id)
                                        onDhikrSelected()
                                    },
                                    onEdit = {
                                        editorTarget = item.dhikr
                                        editorOpen = true
                                    },
                                    onDelete = { deleteTarget = item.dhikr },
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                }
                SnackbarHost(
                    hostState = snackbar,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp),
                )
            }
        }
    }

    if (editorOpen) {
        DhikrEditorDialog(
            existing = editorTarget,
            defaultTarget = state.defaultTarget,
            onDismiss = {
                editorOpen = false
                editorTarget = null
            },
            onSave = { arabic, persianName, english, descriptionFa, descriptionEn, target ->
                val current = editorTarget
                if (current == null) {
                    viewModel.addDhikr(arabic, persianName, english, descriptionFa, descriptionEn, target)
                } else {
                    viewModel.updateDhikr(
                        id = current.id,
                        arabicName = arabic,
                        persianName = persianName,
                        englishName = english,
                        descriptionFa = descriptionFa,
                        descriptionEn = descriptionEn,
                        target = target,
                    )
                }
            },
        )
    }

    deleteTarget?.let { target ->
        ConfirmDialog(
            title = stringResource(R.string.library_delete_title, target.localizedName(persian)),
            body = stringResource(R.string.library_delete_body),
            confirmLabel = stringResource(R.string.nav_delete),
            destructive = true,
            onConfirm = {
                viewModel.deleteDhikr(target.id)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null },
        )
    }
}

@Composable
private fun SectionLabel(text: String, count: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .background(
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f),
                    CircleShape,
                )
                .padding(horizontal = 8.dp, vertical = 2.dp),
        ) {
            Text(
                text = LocalContext.current.localizedNumber(count),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LibraryDhikrCard(
    item: LibraryDhikr,
    selected: Boolean,
    persian: Boolean,
    onSelect: () -> Unit,
    onEdit: (() -> Unit)?,
    onDelete: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val extras = LocalSalavatColors.current
    val context = LocalContext.current
    val borderColor = if (selected) extras.gold else extras.cardBorder
    Surface(
        onClick = onSelect,
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = borderColor,
                shape = MaterialTheme.shapes.large,
            ),
        shape = MaterialTheme.shapes.large,
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        } else {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.86f)
        },
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DhikrMonogram(arabicName = item.dhikr.arabicName, size = 46.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = item.dhikr.arabicName,
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = Amiri, fontSize = 22.sp),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (selected) {
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = stringResource(R.string.library_selected),
                                tint = extras.gold,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Text(
                        text = item.dhikr.localizedName(persian),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                    )
                    Text(
                        text = item.dhikr.description(persian),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (onEdit != null && onDelete != null) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = stringResource(R.string.nav_edit),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.nav_delete),
                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                MetaPill(stringResource(R.string.format_goal, context.localizedNumber(item.dhikr.defaultTarget)))
                Spacer(Modifier.width(6.dp))
                MetaPill(stringResource(R.string.format_today_count, context.localizedNumber(item.todayCount)))
                Spacer(Modifier.weight(1f))
                Text(
                    text = stringResource(R.string.library_total_count, context.localizedNumber(item.totalCount)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun MetaPill(text: String) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
            .padding(horizontal = 9.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DhikrEditorDialog(
    existing: Dhikr?,
    defaultTarget: Int,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, Int) -> Unit,
) {
    var arabic by rememberSaveable(existing?.id) { mutableStateOf(existing?.arabicName.orEmpty()) }
    var persianName by rememberSaveable(existing?.id) { mutableStateOf(existing?.persianName.orEmpty()) }
    var englishName by rememberSaveable(existing?.id) { mutableStateOf(existing?.englishName.orEmpty()) }
    var descriptionFa by rememberSaveable(existing?.id) { mutableStateOf(existing?.descriptionFa.orEmpty()) }
    var descriptionEn by rememberSaveable(existing?.id) { mutableStateOf(existing?.descriptionEn.orEmpty()) }
    var targetText by rememberSaveable(existing?.id) {
        mutableStateOf((existing?.defaultTarget ?: defaultTarget).toString())
    }
    var attempted by rememberSaveable { mutableStateOf(false) }
    val parsedTarget = parseLocalizedInt(targetText)
    val arabicError = attempted && arabic.isBlank()
    val nameError = attempted && persianName.isBlank() && englishName.isBlank()
    val targetError = attempted && (parsedTarget == null || parsedTarget !in 1..1_000_000)
    val valid = arabic.isNotBlank() &&
        (persianName.isNotBlank() || englishName.isNotBlank()) &&
        parsedTarget != null && parsedTarget in 1..1_000_000
    val presets = listOf(33, 100, 500, 1000)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.93f)
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .imePadding(),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(Modifier.navigationBarsPadding()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 22.dp, end = 10.dp, top = 14.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(
                            if (existing == null) R.string.library_add_title else R.string.library_edit_title,
                        ),
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.nav_close))
                    }
                }
                SimpleRowDivider()
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 22.dp, vertical = 16.dp),
                ) {
                    OutlinedTextField(
                        value = arabic,
                        onValueChange = { arabic = it },
                        label = { Text(stringResource(R.string.library_arabic_field)) },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(
                            fontFamily = Amiri,
                            fontSize = 23.sp,
                            textDirection = TextDirection.Rtl,
                        ),
                        singleLine = false,
                        maxLines = 2,
                        isError = arabicError,
                        supportingText = if (arabicError) {
                            { Text(stringResource(R.string.library_arabic_required)) }
                        } else {
                            null
                        },
                        shape = MaterialTheme.shapes.medium,
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = persianName,
                        onValueChange = { persianName = it },
                        label = { Text(stringResource(R.string.library_persian_field)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        isError = nameError,
                        shape = MaterialTheme.shapes.medium,
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = englishName,
                        onValueChange = { englishName = it },
                        label = { Text(stringResource(R.string.library_english_field)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        isError = nameError,
                        supportingText = if (nameError) {
                            { Text(stringResource(R.string.library_name_required)) }
                        } else {
                            null
                        },
                        shape = MaterialTheme.shapes.medium,
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = descriptionFa,
                        onValueChange = { descriptionFa = it },
                        label = { Text(stringResource(R.string.library_description_fa_field)) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 3,
                        shape = MaterialTheme.shapes.medium,
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = descriptionEn,
                        onValueChange = { descriptionEn = it },
                        label = { Text(stringResource(R.string.library_description_en_field)) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 3,
                        shape = MaterialTheme.shapes.medium,
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.library_default_target_field),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        presets.forEach { preset ->
                            FilterChip(
                                selected = parsedTarget == preset,
                                onClick = { targetText = preset.toString() },
                                label = {
                                    Text(LocalContext.current.localizedNumber(preset))
                                },
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = targetText,
                        onValueChange = { value ->
                            targetText = value.filter {
                                it.isDigit() || it in "۰۱۲۳۴۵۶۷۸۹٠١٢٣٤٥٦٧٨٩"
                            }.take(7)
                        },
                        label = { Text(stringResource(R.string.library_default_target_field)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = targetError,
                        supportingText = if (targetError) {
                            { Text(stringResource(R.string.library_target_required)) }
                        } else {
                            null
                        },
                        shape = MaterialTheme.shapes.medium,
                    )
                    Spacer(Modifier.height(8.dp))
                }
                SimpleRowDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.nav_cancel))
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            attempted = true
                            if (valid) {
                                onSave(
                                    arabic.trim(),
                                    persianName.trim(),
                                    englishName.trim(),
                                    descriptionFa.trim(),
                                    descriptionEn.trim(),
                                    parsedTarget!!,
                                )
                            }
                        },
                        shape = CircleShape,
                    ) {
                        Text(
                            text = stringResource(R.string.nav_save),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}

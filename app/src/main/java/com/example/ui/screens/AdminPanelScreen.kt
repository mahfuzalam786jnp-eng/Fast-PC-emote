package com.example.ui.screens

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppLinksConfig
import com.example.model.Emote
import com.example.model.EmoteRarity
import com.example.model.PreviewMediaType
import com.example.ui.EmoteFeedPayload
import com.example.ui.components.EmoteThumbnailArtwork
import com.example.ui.components.RarityBadge
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlatePanel
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.io.File

@Composable
fun AdminPanelScreen(
    isAdmin: Boolean,
    isBusy: Boolean,
    payload: EmoteFeedPayload,
    onBack: () -> Unit,
    onSaveEmote: (Emote, Boolean, (Boolean) -> Unit) -> Unit,
    onDeleteEmote: (Emote) -> Unit,
    onSyncStarterPack: () -> Unit,
    onAddCategory: (String, (Boolean) -> Unit) -> Unit,
    onDeleteCategory: (String, String) -> Unit,
    onUpdateLinks: (String, String) -> Unit
) {
    BackHandler(onBack = onBack)

    if (!isAdmin) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBlack)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = SlatePanel,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CrimsonError),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = CrimsonError,
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = stringResource(R.string.admin_access_denied),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Button(
                        onClick = onBack,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonGreen,
                            contentColor = ObsidianBlack
                        )
                    ) {
                        Text("RETURN")
                    }
                }
            }
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var editingEmote by remember { mutableStateOf<Emote?>(null) }
    var isCreatingNew by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Admin Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlatePanel)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("admin_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Column {
                    Text(
                        text = stringResource(R.string.admin_panel_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = GoldAccent
                    )
                    Text(
                        text = "Authorized Command Access",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonGreen
                    )
                }
            }
        }

        if (isBusy) {
            LinearProgressIndicator(
                color = NeonGreen,
                trackColor = TacticalBorder,
                modifier = Modifier.fillMaxWidth()
            )
        }

        val tabs = listOf("EMOTES", "CATEGORIES", "LINKS")
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = SlatePanel,
            contentColor = NeonGreen,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = GoldAccent
                )
            }
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selectedTab == index) GoldAccent else TextSecondary
                        )
                    },
                    modifier = Modifier.testTag("admin_tab_$title")
                )
            }
        }

        when (selectedTab) {
            0 -> AdminEmotesTab(
                emotes = payload.emotes,
                onAddEmoteClick = {
                    isCreatingNew = true
                    editingEmote = Emote(
                        category = payload.allCategoryNames.firstOrNull { it != "All" } ?: "Dance",
                        rarity = EmoteRarity.RARE.name,
                        previewMediaType = PreviewMediaType.STAGE.raw,
                        stagePreset = "victory_pro",
                        durationSec = 6L
                    )
                },
                onSyncStarterPack = onSyncStarterPack,
                onEditEmote = { emote ->
                    isCreatingNew = false
                    editingEmote = emote
                },
                onQuickToggle = { updated ->
                    onSaveEmote(updated, !updated.starterOnly) {}
                },
                onDeleteEmote = onDeleteEmote
            )
            1 -> AdminCategoriesTab(
                payload = payload,
                onAddCategory = onAddCategory,
                onDeleteCategory = onDeleteCategory
            )
            2 -> AdminLinksTab(
                currentLinks = payload.appLinks,
                onSaveLinks = onUpdateLinks
            )
        }
    }

    if (editingEmote != null) {
        EmoteEditorDialog(
            initialEmote = editingEmote!!,
            isNew = isCreatingNew,
            availableCategories = payload.allCategoryNames.filter {
                !it.equals("All", ignoreCase = true) &&
                    !it.equals("Popular", ignoreCase = true) &&
                    !it.equals("Trending", ignoreCase = true) &&
                    !it.equals("New", ignoreCase = true)
            },
            onDismiss = { editingEmote = null },
            onSave = { emoteToSave ->
                val isEdit = !isCreatingNew && !emoteToSave.starterOnly
                onSaveEmote(emoteToSave, isEdit) { ok ->
                    if (ok) editingEmote = null
                }
            }
        )
    }
}

@Composable
private fun AdminEmotesTab(
    emotes: List<Emote>,
    onAddEmoteClick: () -> Unit,
    onSyncStarterPack: () -> Unit,
    onEditEmote: (Emote) -> Unit,
    onQuickToggle: (Emote) -> Unit,
    onDeleteEmote: (Emote) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onAddEmoteClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_add_emote_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonGreen,
                        contentColor = ObsidianBlack
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("ADD EMOTE", style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = onSyncStarterPack,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_sync_starter_button"),
                    border = BorderStroke(1.dp, GoldAccent),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldAccent),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Filled.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("SYNC CLOUD", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        items(emotes, key = { it.id }) { emote ->
            Surface(
                color = SlatePanel,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, emote.rarityEnum().accentColor.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        EmoteThumbnailArtwork(
                            emote = emote,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(ObsidianBlack)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RarityBadge(rarity = emote.rarityEnum())
                                Text(
                                    text = emote.category.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = emote.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { onEditEmote(emote) },
                            modifier = Modifier.testTag("admin_edit_${emote.id}")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit emote", tint = GoldAccent)
                        }
                        IconButton(
                            onClick = { onDeleteEmote(emote) },
                            modifier = Modifier.testTag("admin_delete_${emote.id}")
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete emote", tint = CrimsonError)
                        }
                    }

                    // Quick Flag Toggles: Trending, New, Featured, Popular
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AdminFlagToggleChip(
                            label = "TRENDING",
                            active = emote.trendingFlag,
                            activeColor = NeonGreen,
                            onClick = { onQuickToggle(emote.copy(trendingFlag = !emote.trendingFlag)) },
                            modifier = Modifier.weight(1f)
                        )
                        AdminFlagToggleChip(
                            label = "NEW",
                            active = emote.newFlag,
                            activeColor = GoldAccent,
                            onClick = { onQuickToggle(emote.copy(newFlag = !emote.newFlag)) },
                            modifier = Modifier.weight(1f)
                        )
                        AdminFlagToggleChip(
                            label = "FEATURED",
                            active = emote.featuredFlag,
                            activeColor = GoldAccent,
                            onClick = { onQuickToggle(emote.copy(featuredFlag = !emote.featuredFlag)) },
                            modifier = Modifier.weight(1f)
                        )
                        AdminFlagToggleChip(
                            label = "POPULAR",
                            active = emote.popularFlag,
                            activeColor = NeonGreen,
                            onClick = { onQuickToggle(emote.copy(popularFlag = !emote.popularFlag)) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminFlagToggleChip(
    label: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(32.dp),
        color = if (active) activeColor.copy(alpha = 0.2f) else ObsidianBlack,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, if (active) activeColor else TacticalBorder)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) activeColor else TextMuted,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EmoteEditorDialog(
    initialEmote: Emote,
    isNew: Boolean,
    availableCategories: List<String>,
    onDismiss: () -> Unit,
    onSave: (Emote) -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(initialEmote.name) }
    var description by remember { mutableStateOf(initialEmote.description) }
    var category by remember { mutableStateOf(initialEmote.category) }
    var rarity by remember { mutableStateOf(initialEmote.rarityEnum()) }
    var mediaType by remember { mutableStateOf(initialEmote.mediaTypeEnum()) }
    var stagePreset by remember { mutableStateOf(initialEmote.stagePreset) }
    var previewUrl by remember { mutableStateOf(initialEmote.previewUrl) }
    var thumbnailUrl by remember { mutableStateOf(initialEmote.thumbnailUrl) }
    var popularFlag by remember { mutableStateOf(initialEmote.popularFlag) }
    var trendingFlag by remember { mutableStateOf(initialEmote.trendingFlag) }
    var newFlag by remember { mutableStateOf(initialEmote.newFlag) }
    var featuredFlag by remember { mutableStateOf(initialEmote.featuredFlag) }
    var validationError by remember { mutableStateOf<String?>(null) }

    // Zero-permission Android Photo Picker for Emote Preview (GIF/Video/Image)
    val previewPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val mimeType = context.contentResolver.getType(uri).orEmpty().lowercase()
            val savedPath = copyPickerMediaToInternal(context, uri, "preview")
            if (savedPath != null) {
                previewUrl = savedPath
                mediaType = when {
                    mimeType.contains("video") -> PreviewMediaType.VIDEO
                    mimeType.contains("gif") -> PreviewMediaType.GIF
                    else -> PreviewMediaType.IMAGE
                }
            }
        }
    }

    // Zero-permission Android Photo Picker for Thumbnail
    val thumbnailPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val savedPath = copyPickerMediaToInternal(context, uri, "thumb")
            if (savedPath != null) {
                thumbnailUrl = savedPath
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedCard,
        title = {
            Text(
                text = if (isNew) "ADD NEW EMOTE" else "EDIT EMOTE",
                style = MaterialTheme.typography.titleLarge,
                color = GoldAccent
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Emote Name") },
                    singleLine = true,
                    colors = editorFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("editor_emote_name")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    maxLines = 3,
                    colors = editorFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("RARITY", style = MaterialTheme.typography.labelMedium, color = GoldAccent)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    EmoteRarity.entries.forEach { item ->
                        FilterChip(
                            selected = rarity == item,
                            onClick = { rarity = item },
                            label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = item.accentColor,
                                selectedLabelColor = ObsidianBlack
                            )
                        )
                    }
                }

                Text("CATEGORY", style = MaterialTheme.typography.labelMedium, color = NeonGreen)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    availableCategories.forEach { cat ->
                        FilterChip(
                            selected = category.equals(cat, ignoreCase = true),
                            onClick = { category = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonGreen,
                                selectedLabelColor = ObsidianBlack
                            )
                        )
                    }
                }

                Text("PREVIEW MEDIA", style = MaterialTheme.typography.labelMedium, color = NeonGreen)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PreviewMediaType.entries.forEach { type ->
                        FilterChip(
                            selected = mediaType == type,
                            onClick = { mediaType = type },
                            label = { Text(type.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            previewPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                            )
                        },
                        modifier = Modifier.weight(1f).testTag("upload_preview_button")
                    ) {
                        Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("UPLOAD PREVIEW", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = {
                            thumbnailPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.weight(1f).testTag("upload_thumbnail_button")
                    ) {
                        Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("UPLOAD THUMB", style = MaterialTheme.typography.labelSmall)
                    }
                }

                OutlinedTextField(
                    value = previewUrl,
                    onValueChange = { previewUrl = it },
                    label = { Text("Preview GIF / Video URL (optional)") },
                    singleLine = true,
                    colors = editorFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = thumbnailUrl,
                    onValueChange = { thumbnailUrl = it },
                    label = { Text("Thumbnail Image URL (optional)") },
                    singleLine = true,
                    colors = editorFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("STAGE PRESET", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "victory_pro" to "Victory Pro",
                        "legendary_aura" to "Dragon Aura",
                        "tactical_dance" to "Cyber Dance",
                        "hero_stage" to "Arena Stage"
                    ).forEach { (key, label) ->
                        FilterChip(
                            selected = stagePreset == key,
                            onClick = { stagePreset = key },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Column {
                    FlagCheckboxRow("Popular Emote", popularFlag) { popularFlag = it }
                    FlagCheckboxRow("Trending Emote", trendingFlag) { trendingFlag = it }
                    FlagCheckboxRow("New Emote", newFlag) { newFlag = it }
                    FlagCheckboxRow("Featured Hero Emote", featuredFlag) { featuredFlag = it }
                }

                if (validationError != null) {
                    Text(
                        text = validationError.orEmpty(),
                        color = CrimsonError,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmedName = name.trim()
                    if (trimmedName.isEmpty() || trimmedName.length > 60) {
                        validationError = "Please enter an emote name (1-60 characters)."
                        return@Button
                    }
                    onSave(
                        initialEmote.copy(
                            name = trimmedName,
                            description = description.trim(),
                            category = category,
                            rarity = rarity.name,
                            previewMediaType = mediaType.raw,
                            stagePreset = stagePreset,
                            previewUrl = previewUrl.trim(),
                            thumbnailUrl = thumbnailUrl.trim(),
                            popularFlag = popularFlag,
                            trendingFlag = trendingFlag,
                            newFlag = newFlag,
                            featuredFlag = featuredFlag,
                            archived = false
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonGreen,
                    contentColor = ObsidianBlack
                ),
                modifier = Modifier.testTag("editor_save_button")
            ) {
                Text("SAVE EMOTE")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun FlagCheckboxRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = NeonGreen,
                checkmarkColor = ObsidianBlack
            )
        )
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
    }
}

@Composable
private fun AdminCategoriesTab(
    payload: EmoteFeedPayload,
    onAddCategory: (String, (Boolean) -> Unit) -> Unit,
    onDeleteCategory: (String, String) -> Unit
) {
    var newCategoryName by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = SlatePanel,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, TacticalBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "ADD CUSTOM CATEGORY",
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldAccent
                    )
                    OutlinedTextField(
                        value = newCategoryName,
                        onValueChange = { newCategoryName = it },
                        label = { Text("Category Name (e.g. Esports, Duo)") },
                        singleLine = true,
                        colors = editorFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("admin_category_input")
                    )
                    Button(
                        onClick = {
                            if (newCategoryName.isNotBlank()) {
                                onAddCategory(newCategoryName.trim()) { ok ->
                                    if (ok) newCategoryName = ""
                                }
                            }
                        },
                        enabled = newCategoryName.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonGreen,
                            contentColor = ObsidianBlack
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("admin_add_category_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("ADD CATEGORY")
                    }
                }
            }
        }

        item {
            Text(
                text = "CUSTOM CLOUD CATEGORIES (${payload.customCategories.size})",
                style = MaterialTheme.typography.titleSmall,
                color = NeonGreen
            )
        }

        if (payload.customCategories.isEmpty()) {
            item {
                Text(
                    text = "No custom categories added yet. Built-in categories are always active.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            }
        } else {
            items(payload.customCategories, key = { it.id }) { cat ->
                Surface(
                    color = SlatePanel,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, TacticalBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(cat.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        IconButton(onClick = { onDeleteCategory(cat.id, cat.name) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete category", tint = CrimsonError)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminLinksTab(
    currentLinks: AppLinksConfig,
    onSaveLinks: (String, String) -> Unit
) {
    var telegramInput by remember { mutableStateOf(currentLinks.telegramUrl) }
    var youtubeInput by remember { mutableStateOf(currentLinks.youtubeUrl) }

    LaunchedEffect(currentLinks.telegramUrl, currentLinks.youtubeUrl) {
        telegramInput = currentLinks.telegramUrl
        youtubeInput = currentLinks.youtubeUrl
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            color = SlatePanel,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "OFFICIAL COMMUNITY LINKS",
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldAccent
                )
                Text(
                    text = "Configure the live URLs used by TELEGRAM SUPPORT and WATCH ON YOUTUBE buttons across the app.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                OutlinedTextField(
                    value = telegramInput,
                    onValueChange = { telegramInput = it },
                    label = { Text("Telegram Support Link") },
                    singleLine = true,
                    colors = editorFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("admin_telegram_input")
                )

                OutlinedTextField(
                    value = youtubeInput,
                    onValueChange = { youtubeInput = it },
                    label = { Text("YouTube Channel Link") },
                    singleLine = true,
                    colors = editorFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("admin_youtube_input")
                )

                Button(
                    onClick = { onSaveLinks(telegramInput, youtubeInput) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_save_links_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonGreen,
                        contentColor = ObsidianBlack
                    )
                ) {
                    Text("SAVE COMMUNITY LINKS", style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = {
                        telegramInput = AppLinksConfig.DEFAULT_TELEGRAM_PLACEHOLDER
                        youtubeInput = AppLinksConfig.DEFAULT_YOUTUBE_PLACEHOLDER
                    },
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, TacticalBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary)
                ) {
                    Text("RESET TO PLACEHOLDERS", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun editorFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = NeonGreen,
    unfocusedBorderColor = TacticalBorder,
    focusedContainerColor = ObsidianBlack,
    unfocusedContainerColor = ObsidianBlack,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedLabelColor = NeonGreen,
    unfocusedLabelColor = TextSecondary
)

private fun copyPickerMediaToInternal(context: Context, uri: Uri, prefix: String): String? {
    return runCatching {
        val dir = File(context.filesDir, "emote_media").apply { mkdirs() }
        val displayName = context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
        }
        val ext = displayName?.substringAfterLast('.', "")?.takeIf { it.isNotBlank() } ?: "bin"
        val destFile = File(dir, "${prefix}_${System.currentTimeMillis()}.$ext")
        context.contentResolver.openInputStream(uri)?.use { input ->
            destFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        Uri.fromFile(destFile).toString()
    }.getOrNull()
}

package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TextButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppListScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()
    val appItems by viewModel.appItems.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val loadError by viewModel.loadError.collectAsStateWithLifecycle()
    val lockedCount by viewModel.lockedAppCount.collectAsStateWithLifecycle()
    val shieldEnabled by viewModel.isShieldEnabled.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showLockedOnly by rememberSaveable { mutableStateOf(false) }
    var showDropdown by rememberSaveable { mutableStateOf(false) }

    val displayedItems = remember(appItems, showLockedOnly) {
        if (showLockedOnly) appItems.filter { it.isLocked } else appItems
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = LedgerMargin)
            ) {
                Column(modifier = Modifier.padding(top = 6.dp)) {
                    LedgerSectionRule(
                        text = "App library",
                        trailing = {
                            Row(
                                modifier = Modifier.testTag("locked_stats_indicator"),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = lockedCount.toString(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "locked",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.Top) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Your apps",
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.testTag("app_list_title")
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Choose what stays private.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LedgerIconButton(
                                onClick = viewModel::refreshInstalledApps,
                                enabled = !isLoading,
                                icon = Icons.Default.Refresh,
                                contentDescription = stringResource(R.string.refresh_apps),
                                tag = "refresh_apps_button"
                            )
                            Box {
                                LedgerIconButton(
                                    onClick = { showDropdown = true },
                                    enabled = true,
                                    icon = Icons.Default.Tune,
                                    contentDescription = "Options and sorting",
                                    tag = "sort_menu_button"
                                )
                                DropdownMenu(
                                    expanded = showDropdown,
                                    onDismissRequest = { showDropdown = false },
                                    shape = MaterialTheme.shapes.medium
                                ) {
                                    val isAlphaSelected = sortOption == SortOption.ALPHABETICAL
                                    DropdownMenuItem(
                                        leadingIcon = {
                                            Icon(
                                                Icons.Default.SortByAlpha,
                                                contentDescription = null,
                                                tint = if (isAlphaSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        },
                                        text = {
                                            Text(
                                                "Alphabetical order",
                                                fontWeight = if (isAlphaSelected) FontWeight.Medium else FontWeight.Normal
                                            )
                                        },
                                        trailingIcon = {
                                            if (isAlphaSelected) Icon(Icons.Default.CheckCircle, contentDescription = null)
                                        },
                                        onClick = {
                                            viewModel.sortOption.value = SortOption.ALPHABETICAL
                                            showDropdown = false
                                        },
                                        modifier = Modifier.testTag("sort_alphabetical")
                                    )
                                    DropdownMenuItem(
                                        leadingIcon = {
                                            Icon(
                                                Icons.Default.Lock,
                                                contentDescription = null,
                                                tint = if (sortOption == SortOption.LOCKED_FIRST) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        },
                                        text = {
                                            Text(
                                                "Locked apps first",
                                                fontWeight = if (sortOption == SortOption.LOCKED_FIRST) FontWeight.Medium else FontWeight.Normal
                                            )
                                        },
                                        trailingIcon = {
                                            if (sortOption == SortOption.LOCKED_FIRST) Icon(Icons.Default.CheckCircle, contentDescription = null)
                                        },
                                        onClick = {
                                            viewModel.sortOption.value = SortOption.LOCKED_FIRST
                                            showDropdown = false
                                        },
                                        modifier = Modifier.testTag("sort_locked_first")
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.relock_apps)) },
                                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                        onClick = {
                                            viewModel.relockApps()
                                            val message = context.getString(
                                                if (viewModel.encryptedPrefs.isShieldEnabled()) R.string.relock_done
                                                else R.string.relock_shield_off
                                            )
                                            showDropdown = false
                                            scope.launch {
                                                snackbarHostState.currentSnackbarData?.dismiss()
                                                snackbarHostState.showSnackbar(message)
                                            }
                                        },
                                        modifier = Modifier.testTag("relock_apps")
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    AppProtectionOverview(
                        lockedCount = lockedCount,
                        totalCount = appItems.size,
                        searchQuery = searchQuery,
                        isShieldEnabled = shieldEnabled,
                        isLoading = isLoading,
                        onShieldClick = {
                            viewModel.updateShieldEnabled(context, !shieldEnabled)
                        }
                    )

                    Spacer(modifier = Modifier.height(18.dp))
                    LedgerRule()
                    Spacer(modifier = Modifier.height(6.dp))
                    LedgerSearchField(
                        value = searchQuery,
                        onValueChange = { viewModel.searchQuery.value = it },
                        placeholder = "Search installed apps"
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                            LedgerTab(
                                text = "All apps",
                                selected = !showLockedOnly,
                                onClick = { showLockedOnly = false },
                                tag = "filter_all_apps"
                            )
                            LedgerTab(
                                text = "Locked",
                                selected = showLockedOnly,
                                onClick = { showLockedOnly = true },
                                tag = "filter_locked_apps"
                            )
                        }
                        Text(
                            text = pluralStringResource(R.plurals.locked_app_count, lockedCount, lockedCount),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LedgerRule()
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isLoading -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 22.dp, end = 16.dp, top = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        items(6) { ShimmerAppRow() }
                    }
                    loadError || displayedItems.isEmpty() -> {
                        val emptyTitle = stringResource(when {
                            loadError -> R.string.app_list_error_title
                            searchQuery.isNotBlank() -> R.string.app_list_no_results
                            showLockedOnly -> R.string.app_list_no_locks
                            else -> R.string.app_list_no_apps
                        })
                        val emptyDescription = stringResource(when {
                            loadError -> R.string.app_list_error_description
                            searchQuery.isNotBlank() -> R.string.app_list_search_hint
                            showLockedOnly -> R.string.app_list_lock_hint
                            else -> R.string.app_list_refresh_hint
                        })
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .padding(28.dp)
                                .testTag("app_list_empty_state")
                        ) {
                            ProtectionIllustration(modifier = Modifier.size(96.dp))
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = emptyTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = emptyDescription,
                                style = MaterialTheme.typography.bodyMedium,
                                lineHeight = 21.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    when {
                                        loadError -> viewModel.refreshInstalledApps()
                                        searchQuery.isNotBlank() -> viewModel.searchQuery.value = ""
                                        showLockedOnly -> showLockedOnly = false
                                        else -> viewModel.refreshInstalledApps()
                                    }
                                },
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.testTag("app_list_empty_action")
                            ) {
                                Text(stringResource(when {
                                    loadError -> R.string.retry
                                    searchQuery.isNotBlank() -> R.string.clear_search
                                    showLockedOnly -> R.string.show_all_apps
                                    else -> R.string.refresh_apps
                                }))
                            }
                        }
                    }
                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 22.dp, end = 16.dp, top = 9.dp, bottom = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        items(
                            items = displayedItems,
                            key = { item -> item.packageName },
                            contentType = { "app_row" }
                        ) { item ->
                            val onToggled = remember(item.packageName) {
                                { isLocked: Boolean -> viewModel.toggleAppLock(item.packageName, isLocked) }
                            }
                            AppRowItem(item = item, onLockToggled = onToggled)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppProtectionOverview(
    lockedCount: Int,
    totalCount: Int,
    searchQuery: String,
    isShieldEnabled: Boolean,
    isLoading: Boolean,
    onShieldClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom
        ) {
            LedgerFigure(
                value = if (isLoading) "—" else lockedCount.toString(),
                label = if (lockedCount == 1) "app locked" else "apps locked",
                modifier = Modifier.weight(1f)
            )
            LedgerFigure(
                value = if (isLoading) "—" else totalCount.toString(),
                label = "in library",
                modifier = Modifier.weight(1f),
                emphasis = false
            )
            Box(modifier = Modifier.padding(bottom = 6.dp)) {
                if (isShieldEnabled) {
                    LedgerStamp(label = "Shield on", tone = StampTone.On)
                } else {
                    LedgerStamp(label = "Shield paused", tone = StampTone.Paused)
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = when {
                isLoading -> "Reading your installed apps."
                !isShieldEnabled -> "App Shield is paused, so nothing is enforced. Turn it back on to keep your locks working."
                searchQuery.isNotBlank() -> "Filtered to $totalCount matching apps."
                totalCount == 0 -> "No apps to show yet. Refresh to read the installed list again."
                else -> "Locks are checked each time one of these apps comes forward."
            },
            style = MaterialTheme.typography.bodySmall,
            color = if (isShieldEnabled) MaterialTheme.colorScheme.onSurfaceVariant
            else MaterialTheme.colorScheme.onSecondaryContainer
        )
        if (!isShieldEnabled) {
            Spacer(modifier = Modifier.height(10.dp))
            TextButton(
                onClick = onShieldClick,
                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp)
            ) {
                Text("Turn App Shield back on", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppRowItem(
    item: AppItem,
    onLockToggled: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current.applicationContext
    val ruleColor by animateColorAsState(
        targetValue = if (item.isLocked) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = tween(180),
        label = "app_entry_rule"
    )
    val lockTint by animateColorAsState(
        targetValue = if (item.isLocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(180),
        label = "app_entry_tint"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .toggleable(value = item.isLocked, role = Role.Switch, onValueChange = onLockToggled)
            .testTag("app_item_${item.packageName}")
    ) {
        // The ruled column margin: green once the entry is locked, ink while open.
        Box(
            modifier = Modifier
                .width(2.dp)
                .height(64.dp)
                .background(ruleColor)
        )
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(start = 14.dp, end = 4.dp, top = 11.dp, bottom = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val bitmapState = produceState(AppIconCache.getIconFromCache(item.packageName), item.packageName) {
                value = withContext(Dispatchers.IO) { AppIconCache.getIcon(context, item.packageName) }
            }
            val bitmap = bitmapState.value
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = null,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(MaterialTheme.shapes.small)
                )
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(MaterialTheme.shapes.small)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(
                        text = item.name.firstOrNull()?.uppercase() ?: "A",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(13.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (item.isLocked) "Locked — asks for your key" else item.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (item.isLocked) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = item.isLocked,
                onCheckedChange = null,
                thumbContent = {
                    AnimatedContent(
                        targetState = item.isLocked,
                        label = "app_switch_icon"
                    ) { locked ->
                        Icon(
                            imageVector = if (locked) Icons.Default.Lock else Icons.Default.LockOpen,
                            contentDescription = null,
                            tint = lockTint,
                            modifier = Modifier.size(SwitchDefaults.IconSize)
                        )
                    }
                },
                // A wash-coloured track fails the 3:1 non-text floor against
                // paper, so the on state is a green track with a paper thumb and
                // the off state is a muted thumb on the shade. The lock glyph in
                // the thumb repeats the state for anyone who cannot use colour.
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.surface,
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                    uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                modifier = Modifier.clearAndSetSemantics { }.testTag("app_switch_${item.packageName}")
            )
        }
    }
}

@Composable
fun ShimmerAppRow() {
    val transition = rememberInfiniteTransition(label = "entry_placeholder")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "placeholder_alpha"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { this.alpha = alpha },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .width(2.dp)
                .height(64.dp)
                .background(MaterialTheme.colorScheme.outlineVariant)
        )
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(start = 14.dp, end = 8.dp, top = 11.dp, bottom = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Spacer(modifier = Modifier.width(13.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Box(
                    Modifier
                        .fillMaxWidth(0.45f)
                        .height(11.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
                Box(
                    Modifier
                        .fillMaxWidth(0.72f)
                        .height(9.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                Modifier
                    .width(44.dp)
                    .height(26.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
        }
    }
}

object AppIconCache {
    private val cache = android.util.LruCache<String, ImageBitmap>(128)

    fun getIconFromCache(packageName: String): ImageBitmap? = cache.get(packageName)

    fun getIcon(context: android.content.Context, packageName: String): ImageBitmap? {
        cache.get(packageName)?.let { return it }
        return try {
            val pm = context.packageManager
            val appInfo = pm.getApplicationInfo(packageName, 0)
            val drawable = appInfo.loadIcon(pm)
            val bitmap = android.graphics.Bitmap.createBitmap(96, 96, android.graphics.Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(bitmap)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            bitmap.asImageBitmap().also { cache.put(packageName, it) }
        } catch (_: Exception) {
            null
        }
    }
}

/**
 * The square icon control: a small hairline square, no circle. Used for the
 * library's refresh and sorting actions and anywhere a compact action is needed.
 */
@Composable
fun LedgerIconButton(
    onClick: () -> Unit,
    enabled: Boolean,
    icon: ImageVector,
    contentDescription: String,
    tag: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(MaterialTheme.shapes.small)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.small)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(19.dp)
        )
    }
}

/**
 * A filter that is a line of text with a rule under the current choice, not a
 * pill. The rule is the only signal, so it survives a colour-blind reader.
 */
@Composable
fun LedgerTab(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(tag)
            .padding(bottom = 7.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(
                    if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
                )
        )
    }
}

/** A search field drawn as a ruled line rather than a boxed pill. */
@Composable
fun LedgerSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    tag: String = "app_search_bar"
) {
    Column(modifier = modifier.fillMaxWidth()) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onSurface
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        innerTextField()
                    }
                    if (value.isNotEmpty()) {
                        IconButton(onClick = { onValueChange("") }, modifier = Modifier.size(28.dp)) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag(tag)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outline)
        )
    }
}


/**
 * Design preview: the ledger's entry list at its two states, without the
 * ViewModel. Roborazzi captures this in the design screenshot test so a restyle
 * can be reviewed in CI without a device.
 */
@Composable
fun AppLibraryLedgerPreview(
    items: List<AppItem>,
    lockedCount: Int,
    shieldOn: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.padding(horizontal = LedgerMargin)) {
            LedgerSectionRule(text = "App library")
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Your apps",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Choose what stays private.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                LedgerFigure(
                    value = lockedCount.toString(),
                    label = if (lockedCount == 1) "app locked" else "apps locked",
                    modifier = Modifier.weight(1f)
                )
                LedgerFigure(
                    value = items.size.toString(),
                    label = "in library",
                    modifier = Modifier.weight(1f),
                    emphasis = false
                )
                Box(modifier = Modifier.padding(bottom = 6.dp)) {
                    LedgerStamp(
                        label = if (shieldOn) "Shield on" else "Shield paused",
                        tone = if (shieldOn) StampTone.On else StampTone.Paused
                    )
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            LedgerRule()
            Spacer(modifier = Modifier.height(6.dp))
            LedgerSearchField(value = "", onValueChange = {}, placeholder = "Search installed apps")
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    LedgerTab(text = "All apps", selected = true, onClick = {}, tag = "preview_all")
                    LedgerTab(text = "Locked", selected = false, onClick = {}, tag = "preview_locked")
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            LedgerRule()
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = LedgerMargin, end = 16.dp, top = 9.dp)
        ) {
            items.forEach { item ->
                AppRowItem(item = item, onLockToggled = {})
                LedgerRule(startInset = 56.dp)
            }
        }
    }
}

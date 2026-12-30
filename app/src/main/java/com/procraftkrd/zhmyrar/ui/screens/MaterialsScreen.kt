package com.procraftkrd.zhmyrar.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.gestures.scrollBy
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.procraftkrd.zhmyrar.data.model.MaterialItem
import com.procraftkrd.zhmyrar.ui.components.MiuixInsetDivider
import com.procraftkrd.zhmyrar.ui.components.MiuixSegmentedToggle
import com.procraftkrd.zhmyrar.ui.i18n.LocalAppStrings
import com.procraftkrd.zhmyrar.ui.theme.LocalSemanticColors
import com.procraftkrd.zhmyrar.utils.ArabicNumerals
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.basic.rememberTopAppBarState
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.SmoothRoundedCornerShape
import top.yukonga.miuix.kmp.utils.overScrollVertical

@Composable
fun MaterialsScreen(
    materials: List<MaterialItem>,
    collapsedCategories: Set<String>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onToggleCategoryCollapse: (String) -> Unit,
    onAddMaterial: (String, String, String, Double) -> Unit,
    onEditMaterial: (MaterialItem) -> Unit,
    onDeleteMaterial: (MaterialItem) -> Unit,
    onReorderMaterials: (List<MaterialItem>) -> Unit,
    onHaptic: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val semantic = LocalSemanticColors.current
    val eastern = strings.useEasternDigits
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val scrollBehavior = MiuixScrollBehavior(rememberTopAppBarState())

    var isAddFormExpanded by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newNameError by remember { mutableStateOf(false) }
    var newCategory by remember { mutableStateOf("کانزا") }
    var customCategories by remember { mutableStateOf<List<String>>(emptyList()) }
    var isAddingCategory by remember { mutableStateOf(false) }
    var customCategoryDraft by remember { mutableStateOf("") }
    var newUnit by remember { mutableStateOf("kg") }
    var newPriceText by remember { mutableStateOf("") }
    var categoryDropdownOpen by remember { mutableStateOf(false) }

    BackHandler(enabled = categoryDropdownOpen || isAddingCategory || isAddFormExpanded) {
        when {
            categoryDropdownOpen -> categoryDropdownOpen = false
            isAddingCategory -> {
                isAddingCategory = false
                customCategoryDraft = ""
            }
            isAddFormExpanded -> isAddFormExpanded = false
        }
    }

    // Smooth, zero-stuck drag reordering state
    var localMaterials by remember(materials) { mutableStateOf(materials) }
    val latestLocalMaterials by rememberUpdatedState(localMaterials)
    var draggingItemId by remember { mutableStateOf<String?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    val rowHeights = remember { mutableStateMapOf<String, Int>() }
    val defaultRowHeightPx = with(density) { 64.dp.toPx() }
    val autoScrollEdgePx = with(density) { 72.dp.toPx() }

    val availableCategories = remember(localMaterials, customCategories) {
        (listOf("کانزا", "خۆراک", "گشتی") +
            localMaterials.map { it.category.ifBlank { "گشتی" } } +
            customCategories).distinct()
    }
    val orderedCategories = remember(localMaterials) {
        val present = localMaterials.map { it.category.ifBlank { "گشتی" } }.toSet()
        val builtInOrder = listOf("کانزا", "خۆراک", "گشتی")
        val builtIns = builtInOrder.filter { it in present }
        val customs = (present - builtInOrder.toSet()).sorted()
        builtIns + customs
    }
    val filteredMaterials = remember(localMaterials, searchQuery) {
        if (searchQuery.isBlank()) localMaterials
        else {
            val q = searchQuery.trim().lowercase()
            localMaterials.filter {
                it.name.lowercase().contains(q) || it.category.lowercase().contains(q)
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = strings.tabMaterials,
            scrollBehavior = scrollBehavior,
            color = MiuixTheme.colorScheme.background,
            actions = {
                IconButton(
                    onClick = { onHaptic(); isAddFormExpanded = !isAddFormExpanded },
                    minWidth = 40.dp,
                    minHeight = 40.dp,
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Icon(
                        imageVector = if (isAddFormExpanded) Icons.Rounded.Close else Icons.Rounded.Add,
                        contentDescription = strings.addMaterialTitle,
                        tint = MiuixTheme.colorScheme.onBackground,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .then(if (draggingItemId == null) Modifier.overScrollVertical() else Modifier)
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            userScrollEnabled = draggingItemId == null
        ) {
            // Add Material Card with theme-matched inline dropdown + "Add category"
            item(key = "add_form") {
                AnimatedVisibility(
                    visible = isAddFormExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        insideMargin = PaddingValues(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = strings.addMaterialTitle,
                                style = MiuixTheme.textStyles.headline1,
                                color = MiuixTheme.colorScheme.onSurface
                            )
                            TextField(
                                value = newName,
                                onValueChange = {
                                    newName = it
                                    if (it.isNotBlank()) newNameError = false
                                },
                                label = strings.materialNameLabel,
                                backgroundColor = MiuixTheme.colorScheme.secondaryContainer,
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (newNameError) {
                                Text(
                                    strings.materialNameRequired,
                                    style = MiuixTheme.textStyles.footnote2,
                                    color = semantic.danger
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(SmoothRoundedCornerShape(14.dp))
                                    .background(MiuixTheme.colorScheme.secondaryContainer)
                            ) {
                                val arrowRotation by animateFloatAsState(
                                    targetValue = if (categoryDropdownOpen) 180f else 0f,
                                    label = "catDropdownArrow"
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onHaptic()
                                            categoryDropdownOpen = !categoryDropdownOpen
                                        }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                        Text(
                                            text = strings.categoryLabel,
                                            style = MiuixTheme.textStyles.footnote2,
                                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                        )
                                        Text(
                                            text = strings.displayCategory(newCategory),
                                            style = MiuixTheme.textStyles.headline2,
                                            fontWeight = FontWeight.Medium,
                                            color = MiuixTheme.colorScheme.onSurface
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .rotate(arrowRotation)
                                    )
                                }

                                AnimatedVisibility(
                                    visible = categoryDropdownOpen,
                                    enter = expandVertically() + fadeIn(),
                                    exit = shrinkVertically() + fadeOut()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(MiuixTheme.colorScheme.surfaceContainerHigh)
                                    ) {
                                        availableCategories.forEach { cat ->
                                            val isSelected = newCategory == cat
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        onHaptic()
                                                        newCategory = cat
                                                        categoryDropdownOpen = false
                                                        isAddingCategory = false
                                                    }
                                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = strings.displayCategory(cat),
                                                    style = MiuixTheme.textStyles.body1,
                                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                                    color = if (isSelected) MiuixTheme.colorScheme.primary
                                                    else MiuixTheme.colorScheme.onSurface
                                                )
                                                if (isSelected) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Check,
                                                        contentDescription = null,
                                                        tint = MiuixTheme.colorScheme.primary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                            MiuixInsetDivider(startIndent = 16.dp, endIndent = 16.dp)
                                        }

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    onHaptic()
                                                    isAddingCategory = true
                                                    categoryDropdownOpen = false
                                                }
                                                .padding(horizontal = 16.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Add,
                                                contentDescription = null,
                                                tint = MiuixTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = strings.addCategoryLabel,
                                                style = MiuixTheme.textStyles.body1,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MiuixTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }

                            AnimatedVisibility(
                                visible = isAddingCategory,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextField(
                                        value = customCategoryDraft,
                                        onValueChange = { customCategoryDraft = it },
                                        label = strings.categoryCustomHint,
                                        backgroundColor = MiuixTheme.colorScheme.secondaryContainer,
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = {
                                            onHaptic()
                                            val trimmed = customCategoryDraft.trim()
                                            if (trimmed.isNotEmpty()) {
                                                if (!availableCategories.contains(trimmed)) {
                                                    customCategories = customCategories + trimmed
                                                }
                                                newCategory = trimmed
                                            }
                                            customCategoryDraft = ""
                                            isAddingCategory = false
                                        },
                                        backgroundColor = MiuixTheme.colorScheme.primary,
                                        cornerRadius = 12.dp,
                                        minWidth = 48.dp,
                                        minHeight = 48.dp
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = strings.save,
                                            tint = MiuixTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            MiuixSegmentedToggle(
                                options = listOf(strings.unitKgLong, strings.unitPieceLong),
                                selectedIndex = if (newUnit == "piece") 1 else 0,
                                onSelect = { idx ->
                                    onHaptic()
                                    newUnit = if (idx == 1) "piece" else "kg"
                                }
                            )

                            TextField(
                                value = ArabicNumerals.localizeDigits(newPriceText, eastern),
                                onValueChange = { newPriceText = ArabicNumerals.sanitizeDecimalInput(it) },
                                label = strings.basePriceLabel,
                                backgroundColor = MiuixTheme.colorScheme.secondaryContainer,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Button(
                                onClick = {
                                    if (newName.isBlank()) {
                                        newNameError = true
                                        return@Button
                                    }
                                    val resolvedCategory = if (isAddingCategory && customCategoryDraft.isNotBlank()) {
                                        val c = customCategoryDraft.trim()
                                        if (!availableCategories.contains(c)) customCategories = customCategories + c
                                        c
                                    } else {
                                        newCategory
                                    }
                                    onAddMaterial(
                                        newName,
                                        resolvedCategory,
                                        newUnit,
                                        newPriceText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                                    )
                                    newName = ""
                                    newPriceText = ""
                                    newNameError = false
                                    customCategoryDraft = ""
                                    isAddingCategory = false
                                    categoryDropdownOpen = false
                                    isAddFormExpanded = false
                                },
                                colors = ButtonDefaults.buttonColorsPrimary(),
                                cornerRadius = 14.dp,
                                minHeight = 48.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    strings.save,
                                    style = MiuixTheme.textStyles.button,
                                    color = MiuixTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Search bar
            item(key = "search_bar") {
                TextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    label = strings.searchPlaceholder,
                    backgroundColor = MiuixTheme.colorScheme.surface,
                    cornerRadius = 16.dp,
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
                            modifier = Modifier.padding(start = 14.dp).size(20.dp)
                        )
                    },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = onClearSearch, minWidth = 38.dp, minHeight = 38.dp) {
                                Icon(Icons.Rounded.Close, contentDescription = strings.cancel, tint = MiuixTheme.colorScheme.onSurfaceVariantActions, modifier = Modifier.size(18.dp))
                            }
                        }
                    } else null,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )
            }

            if (filteredMaterials.isEmpty() && searchQuery.isNotEmpty()) {
                item(key = "search_empty") {
                    Card(insideMargin = PaddingValues(vertical = 36.dp, horizontal = 20.dp)) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = MiuixTheme.colorScheme.onSurfaceVariantActions, modifier = Modifier.size(32.dp))
                            Text(strings.searchEmptyTitle, style = MiuixTheme.textStyles.headline2, color = MiuixTheme.colorScheme.onSurface)
                            Text(strings.searchEmptyDesc, style = MiuixTheme.textStyles.footnote1, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                        }
                    }
                }
            } else {
                orderedCategories.forEach { category ->
                    val categoryMaterials = filteredMaterials.filter { it.category.ifBlank { "گشتی" } == category }
                    if (categoryMaterials.isNotEmpty()) {
                        val isCollapsed = collapsedCategories.contains(category) && searchQuery.isEmpty()

                        item(key = "cat_header_$category") {
                            val rotation by animateFloatAsState(if (isCollapsed) 90f else 0f, label = "chevronRotation")
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp, bottom = 4.dp)
                                    .clip(SmoothRoundedCornerShape(10.dp))
                                    .clickable { onToggleCategoryCollapse(category) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "${strings.displayCategory(category)}  ·  ${ArabicNumerals.localizeDigits(categoryMaterials.size, eastern)}",
                                    style = MiuixTheme.textStyles.subtitle,
                                    color = MiuixTheme.colorScheme.onBackgroundVariant
                                )
                                Icon(
                                    Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = MiuixTheme.colorScheme.onBackgroundVariant,
                                    modifier = Modifier.size(18.dp).rotate(rotation)
                                )
                            }
                        }

                        if (!isCollapsed) {
                            // Individual LazyColumn items enable native 60/120fps animateItem() spring
                            // placement animations while keeping the seamless grouped HyperOS card look!
                            itemsIndexed(
                                items = categoryMaterials,
                                key = { _, mat -> mat.id }
                            ) { rowIdx, mat ->
                                val isDragging = draggingItemId == mat.id
                                val isFirst = rowIdx == 0
                                val isLast = rowIdx == categoryMaterials.lastIndex
                                val unitLabel = if (mat.unit == "piece") strings.unitPieceShort else strings.unitKgShort
                                val canDrag = searchQuery.isBlank()

                                val rowScale by animateFloatAsState(
                                    targetValue = if (isDragging) 1.03f else 1f,
                                    animationSpec = spring(dampingRatio = 0.8f, stiffness = 500f),
                                    label = "dragScale"
                                )
                                val rowElevation by animateDpAsState(
                                    targetValue = if (isDragging) 10.dp else 0.dp,
                                    animationSpec = spring(dampingRatio = 0.85f, stiffness = 450f),
                                    label = "dragElevation"
                                )
                                val rowBg by animateColorAsState(
                                    targetValue = if (isDragging) {
                                        MiuixTheme.colorScheme.surfaceContainerHigh
                                    } else {
                                        MiuixTheme.colorScheme.surface
                                    },
                                    label = "dragBg"
                                )

                                val rowShape = when {
                                    isDragging -> SmoothRoundedCornerShape(16.dp)
                                    isFirst && isLast -> SmoothRoundedCornerShape(16.dp)
                                    isFirst -> RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                                    isLast -> RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
                                    else -> RectangleShape
                                }

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .zIndex(if (isDragging) 100f else 0f)
                                        .then(
                                            // Only animate neighbors gliding out of the way; NEVER animate the
                                            // dragged item itself or placementSpec fights manual dragOffsetY!
                                            if (!isDragging) {
                                                Modifier.animateItem(
                                                    fadeInSpec = null,
                                                    fadeOutSpec = null,
                                                    placementSpec = spring(
                                                        dampingRatio = 0.88f,
                                                        stiffness = 420f
                                                    )
                                                )
                                            } else Modifier
                                        )
                                        .graphicsLayer {
                                            translationY = if (isDragging) dragOffsetY else 0f
                                            scaleX = rowScale
                                            scaleY = rowScale
                                        }
                                        .shadow(elevation = rowElevation, shape = rowShape, clip = false)
                                        .clip(rowShape)
                                        .background(rowBg)
                                        .onGloballyPositioned { coords ->
                                            rowHeights[mat.id] = coords.size.height
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 11.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        // Dedicated drag handle: immediately consumes touch so LazyColumn never steals drag
                                        Box(
                                            modifier = Modifier
                                                .size(width = 38.dp, height = 42.dp)
                                                .clip(SmoothRoundedCornerShape(10.dp))
                                                .then(
                                                    if (canDrag) {
                                                        Modifier.pointerInput(mat.id) {
                                                            awaitEachGesture {
                                                                val down = awaitFirstDown(requireUnconsumed = false)
                                                                down.consume()
                                                                onHaptic()
                                                                draggingItemId = mat.id
                                                                dragOffsetY = 0f
                                                                var reordered = false

                                                                try {
                                                                    drag(down.id) { change ->
                                                                        val deltaY = change.positionChange().y
                                                                        change.consume()
                                                                        dragOffsetY += deltaY

                                                                        val currentList = latestLocalMaterials
                                                                        val idx = currentList.indexOfFirst { it.id == mat.id }
                                                                        if (idx == -1) return@drag

                                                                        val targetCat = currentList[idx].category.ifBlank { "گشتی" }
                                                                        val myHeight = (rowHeights[mat.id]?.toFloat() ?: defaultRowHeightPx)
                                                                            .coerceAtLeast(36f)
                                                                        val swapThreshold = myHeight * 0.62f

                                                                        if (dragOffsetY > swapThreshold) {
                                                                            val nextIdx = ((idx + 1) until currentList.size)
                                                                                .firstOrNull { currentList[it].category.ifBlank { "گشتی" } == targetCat }
                                                                            if (nextIdx != null) {
                                                                                val nextHeight = (rowHeights[currentList[nextIdx].id]?.toFloat() ?: myHeight)
                                                                                    .coerceAtLeast(36f)
                                                                                val updated = currentList.toMutableList()
                                                                                val item = updated.removeAt(idx)
                                                                                updated.add(nextIdx, item)
                                                                                localMaterials = updated
                                                                                dragOffsetY -= nextHeight
                                                                                reordered = true
                                                                                onHaptic()
                                                                            }
                                                                        } else if (dragOffsetY < -swapThreshold) {
                                                                            val prevIdx = ((idx - 1) downTo 0)
                                                                                .firstOrNull { currentList[it].category.ifBlank { "گشتی" } == targetCat }
                                                                            if (prevIdx != null) {
                                                                                val prevHeight = (rowHeights[currentList[prevIdx].id]?.toFloat() ?: myHeight)
                                                                                    .coerceAtLeast(36f)
                                                                                val updated = currentList.toMutableList()
                                                                                val item = updated.removeAt(idx)
                                                                                updated.add(prevIdx, item)
                                                                                localMaterials = updated
                                                                                dragOffsetY += prevHeight
                                                                                reordered = true
                                                                                onHaptic()
                                                                            }
                                                                        }

                                                                        // Gentle edge auto-scroll when dragging near top/bottom of viewport
                                                                        val itemInfo = listState.layoutInfo.visibleItemsInfo
                                                                            .firstOrNull { it.key == mat.id }
                                                                        if (itemInfo != null) {
                                                                            val viewportEnd = listState.layoutInfo.viewportEndOffset
                                                                            val itemTop = itemInfo.offset + dragOffsetY
                                                                            val itemBottom = itemTop + itemInfo.size
                                                                            if (itemBottom > viewportEnd - autoScrollEdgePx) {
                                                                                scope.launch { listState.scrollBy(18f) }
                                                                            } else if (itemTop < autoScrollEdgePx) {
                                                                                scope.launch { listState.scrollBy(-18f) }
                                                                            }
                                                                        }
                                                                    }
                                                                } finally {
                                                                    val finalOrder = latestLocalMaterials
                                                                    draggingItemId = null
                                                                    dragOffsetY = 0f
                                                                    if (reordered) {
                                                                        onReorderMaterials(finalOrder)
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    } else Modifier
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Rounded.DragIndicator,
                                                contentDescription = strings.dragToReorder,
                                                tint = when {
                                                    isDragging -> MiuixTheme.colorScheme.primary
                                                    canDrag -> MiuixTheme.colorScheme.onSurfaceVariantActions
                                                    else -> MiuixTheme.colorScheme.onSurfaceVariantActions.copy(alpha = 0.25f)
                                                },
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }

                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    mat.name,
                                                    style = MiuixTheme.textStyles.headline2,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MiuixTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                Text(
                                                    "($unitLabel)",
                                                    style = MiuixTheme.textStyles.footnote2,
                                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                                )
                                            }
                                            Text(
                                                "${ArabicNumerals.formatMoney(mat.defaultPrice, eastern)} ${strings.currency}",
                                                style = MiuixTheme.textStyles.footnote1,
                                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                            )
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            IconButton(
                                                onClick = { onEditMaterial(mat) },
                                                backgroundColor = MiuixTheme.colorScheme.tertiaryContainer,
                                                cornerRadius = 12.dp,
                                                minWidth = 38.dp,
                                                minHeight = 38.dp
                                            ) {
                                                Icon(
                                                    Icons.Rounded.Edit,
                                                    contentDescription = strings.editTitle,
                                                    tint = MiuixTheme.colorScheme.onTertiaryContainer,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = { onDeleteMaterial(mat) },
                                                backgroundColor = semantic.dangerContainer,
                                                cornerRadius = 12.dp,
                                                minWidth = 38.dp,
                                                minHeight = 38.dp
                                            ) {
                                                Icon(
                                                    Icons.Rounded.DeleteOutline,
                                                    contentDescription = strings.deleteLabel,
                                                    tint = semantic.onDangerContainer,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }

                                    if (!isLast && !isDragging) {
                                        MiuixInsetDivider(startIndent = 58.dp, endIndent = 16.dp)
                                    }
                                }
                            }

                            item(key = "cat_spacer_$category") {
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

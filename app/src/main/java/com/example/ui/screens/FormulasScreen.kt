package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FormulaItem
import com.example.data.FormulaPriority
import com.example.data.FormulaVaultData
import com.example.ui.StudyUiState
import com.example.ui.components.MathFormulaView
import com.example.ui.theme.AmberBright
import com.example.ui.theme.CyanBright
import com.example.ui.theme.EmeraldBright
import com.example.util.PacingEngine

@Composable
fun FormulasScreen(
    state: StudyUiState,
    modifier: Modifier = Modifier
) {
    val activeDay = PacingEngine.activeDayNumber(state.plan)
    val todaySchedule = state.plan.schedule44Days.firstOrNull { it.day == activeDay } ?: state.plan.schedule44Days.first()
    val warmUpChapter = remember(todaySchedule.mathsFocus) {
        FormulaVaultData.detectChapterForMathsFocus(todaySchedule.mathsFocus)
    }
    val warmUpFormulas = remember(warmUpChapter) {
        FormulaVaultData.formulasForChapter(warmUpChapter)
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedChapter by remember { mutableStateOf("All") }
    var blurAllFormulas by remember { mutableStateOf(false) }
    var revealedIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    val displayedFormulas = remember(searchQuery, selectedChapter) {
        val q = searchQuery.trim().lowercase()
        FormulaVaultData.allFormulas
            .filter { item ->
                val matchesChapter = selectedChapter == "All" || item.chapter == selectedChapter
                val matchesSearch = q.isEmpty() ||
                    item.title.lowercase().contains(q) ||
                    item.chapter.lowercase().contains(q) ||
                    item.whenToUse.lowercase().contains(q) ||
                    item.keywords.any { it.contains(q) }
                matchesChapter && matchesSearch
            }
            .sortedWith(compareBy<FormulaItem> { it.chapter }.thenBy { it.priority.rank })
    }

    val chapterPills = remember { listOf("All") + FormulaVaultData.chapters }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item {
            Column {
                Text(
                    text = "GBSHSE CLASS 12 COMMERCE",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyanBright
                )
                Text(
                    text = "Maths Formula Vault",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // 1. Today's Morning Warm-Up Banner + Blur Toggle
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                AmberBright.copy(alpha = 0.16f),
                                MaterialTheme.colorScheme.surfaceContainerHigh,
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    )
                    .border(1.dp, AmberBright.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.WbSunny, contentDescription = null, tint = AmberBright, modifier = Modifier.size(20.dp))
                            Column {
                                Text(
                                    text = "7:00 AM MORNING WARM-UP • DAY $activeDay",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberBright
                                )
                                Text(
                                    text = warmUpChapter,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Text(
                        text = "Matched to today's topic: \"${todaySchedule.mathsFocus}\" (${warmUpFormulas.size} key formulas)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (blurAllFormulas) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = null,
                                    tint = if (blurAllFormulas) EmeraldBright else CyanBright,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(
                                        text = "Blur Formulas (Test Myself)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (blurAllFormulas) "Tap any card to peek & check your memory" else "Turn on for 15-min closed-book warm-up",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = blurAllFormulas,
                                onCheckedChange = {
                                    blurAllFormulas = it
                                    revealedIds = emptySet()
                                },
                                modifier = Modifier.testTag("blur_formulas_switch")
                            )
                        }
                    }
                }
            }
        }

        // Warm-up formula cards (shown when viewing All and no active search)
        if (selectedChapter == "All" && searchQuery.isBlank()) {
            item {
                Text(
                    text = "TODAY'S WARM-UP SET (${warmUpFormulas.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = AmberBright
                )
            }
            items(warmUpFormulas, key = { "warmup_${it.id}" }) { item ->
                val isBlurred = blurAllFormulas && item.id !in revealedIds
                FormulaVaultCard(
                    item = item,
                    isBlurred = isBlurred,
                    onToggleReveal = {
                        if (blurAllFormulas) {
                            revealedIds = if (item.id in revealedIds) revealedIds - item.id else revealedIds + item.id
                        }
                    }
                )
            }
        }

        // 2. Fast Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search formula, chapter, or keyword (e.g. LIATE, Annuity)...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = CyanBright) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("formula_search_input")
            )
        }

        // 3. Horizontal Chapter Filter Pills
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                chapterPills.forEach { chapter ->
                    val selected = selectedChapter == chapter
                    FilterChip(
                        selected = selected,
                        onClick = { selectedChapter = chapter },
                        label = { Text(chapter) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldBright.copy(alpha = 0.2f),
                            selectedLabelColor = EmeraldBright
                        ),
                        modifier = Modifier.testTag("formula_chapter_${chapter.lowercase().replace(" ", "_").replace("&", "and")}")
                    )
                }
            }
        }

        // Section Label
        item {
            val sectionTitle = if (selectedChapter == "All") {
                "ALL CHAPTERS • ${displayedFormulas.size} FORMULAS"
            } else {
                "${selectedChapter.uppercase()} • ${displayedFormulas.size} FORMULAS"
            }
            Text(
                text = sectionTitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Spacious Formula Cards (strictly sorted Must-Know → Standard → Rare)
        if (displayedFormulas.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("No formulas match \"$searchQuery\"", style = MaterialTheme.typography.titleMedium)
                        Text("Try keywords like matrix, chain, integral, binomial, annuity, or goodwill.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            items(displayedFormulas, key = { it.id }) { item ->
                val isBlurred = blurAllFormulas && item.id !in revealedIds
                FormulaVaultCard(
                    item = item,
                    isBlurred = isBlurred,
                    onToggleReveal = {
                        if (blurAllFormulas) {
                            revealedIds = if (item.id in revealedIds) revealedIds - item.id else revealedIds + item.id
                        }
                    }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun FormulaVaultCard(
    item: FormulaItem,
    isBlurred: Boolean,
    onToggleReveal: () -> Unit
) {
    val (pillBg, pillFg) = when (item.priority) {
        FormulaPriority.MUST_KNOW -> EmeraldBright.copy(alpha = 0.16f) to EmeraldBright
        FormulaPriority.STANDARD -> CyanBright.copy(alpha = 0.16f) to CyanBright
        FormulaPriority.RARE -> MaterialTheme.colorScheme.surfaceContainerHighest to MaterialTheme.colorScheme.onSurfaceVariant
    }

    val cardBorder = when (item.priority) {
        FormulaPriority.MUST_KNOW -> EmeraldBright.copy(alpha = 0.42f)
        FormulaPriority.STANDARD -> MaterialTheme.colorScheme.outlineVariant
        FormulaPriority.RARE -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, cardBorder, RoundedCornerShape(22.dp))
            .clickable(onClick = onToggleReveal)
            .testTag("formula_card_${item.id}")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Title + Priority Pill Badge
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = pillBg
                    ) {
                        Text(
                            text = item.priority.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = pillFg,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = item.chapter,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }

                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Large Centered Clean Stacked Math Display
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 14.dp, vertical = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .then(if (isBlurred) Modifier.blur(12.dp).alpha(0.06f) else Modifier),
                    contentAlignment = Alignment.Center
                ) {
                    MathFormulaView(
                        expr = item.formula,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 18.sp
                    )
                }

                if (isBlurred) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Filled.Visibility, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(14.dp))
                            Text(
                                text = "Tap to Reveal",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldBright
                            )
                        }
                    }
                }
            }

            // Short "When to Use" plain-English helper line
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CyanBright.copy(alpha = 0.08f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lightbulb,
                        contentDescription = null,
                        tint = CyanBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "When to Use: ${item.whenToUse}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

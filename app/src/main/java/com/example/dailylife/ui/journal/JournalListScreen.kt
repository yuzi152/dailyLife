package com.example.dailylife.ui.journal

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.dailylife.data.db.entity.JournalEntity
import com.example.dailylife.ui.components.ConfirmDialog
import com.example.dailylife.ui.components.EmptyState
import com.example.dailylife.ui.components.SimpleTopBar
import com.example.dailylife.util.DateUtils
import com.example.dailylife.util.isWideLayout

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalListScreen(
    journals: List<JournalEntity>,
    onAddClick: () -> Unit,
    onJournalClick: (Long) -> Unit,
    onDelete: (Long) -> Unit,
) {
    val wideLayout = isWideLayout()
    var searchQuery by remember { mutableStateOf("") }
    var moodFilter by remember { mutableStateOf(-1) }  // -1 = all

    val moodEmojis = listOf("😐", "😊", "😌", "🤩", "😢")
    val moodLabels = listOf("平静", "开心", "放松", "充满活力", "难过")

    val filteredJournals = remember(journals, searchQuery, moodFilter) {
        if (searchQuery.isBlank() && moodFilter == -1) journals
        else journals.filter { journal ->
            val matchesSearch = searchQuery.isBlank() ||
                journal.title.contains(searchQuery, ignoreCase = true) ||
                journal.content.contains(searchQuery, ignoreCase = true)
            val matchesMood = moodFilter == -1 || journal.mood == moodFilter
            matchesSearch && matchesMood
        }
    }

    Scaffold(
        topBar = { SimpleTopBar(title = "日记") },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = Color(0xFF1A1A1A),
                contentColor = Color.White,
                modifier = Modifier.navigationBarsPadding(),
            ) { Icon(Icons.Filled.Add, contentDescription = "写日记") }
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("搜索日记标题或内容...") },
                leadingIcon = {
                    Icon(
                        Icons.Filled.Search,
                        contentDescription = "搜索",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "清除")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.onSurface,
                    focusedLabelColor = MaterialTheme.colorScheme.onSurface,
                    cursorColor = MaterialTheme.colorScheme.onSurface,
                ),
            )

            // Mood filter chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilterChip(
                        selected = moodFilter == -1,
                        onClick = { moodFilter = -1 },
                        label = { Text("全部") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.onSurface,
                            selectedLabelColor = MaterialTheme.colorScheme.surface,
                        ),
                    )
                }
                items(moodEmojis.size) { index ->
                    FilterChip(
                        selected = moodFilter == index,
                        onClick = {
                            moodFilter = if (moodFilter == index) -1 else index
                        },
                        label = { Text("${moodEmojis[index]} ${moodLabels[index]}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.onSurface,
                            selectedLabelColor = MaterialTheme.colorScheme.surface,
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Content
            if (journals.isEmpty()) {
                EmptyState(
                    icon = Icons.Outlined.MenuBook,
                    message = "还没有日记\n记录今天的心情吧",
                    modifier = Modifier.weight(1f),
                )
            } else if (filteredJournals.isEmpty()) {
                EmptyState(
                    icon = Icons.Outlined.SearchOff,
                    message = "没有找到匹配的日记",
                    modifier = Modifier.weight(1f),
                )
            } else if (wideLayout) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp),
                ) {
                    items(filteredJournals, key = { it.id }) { journal ->
                        JournalCard(
                            journal = journal,
                            onClick = { onJournalClick(journal.id) },
                            onLongClick = { onDelete(journal.id) },
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp),
                ) {
                    items(filteredJournals, key = { it.id }) { journal ->
                        JournalCard(
                            journal = journal,
                            onClick = { onJournalClick(journal.id) },
                            onLongClick = { onDelete(journal.id) },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun JournalCard(
    journal: JournalEntity,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val moodEmojis = listOf("😐", "😊", "😌", "🤩", "😢")
    var showDeleteDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = { showDeleteDialog = true },
            ),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(40.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = moodEmojis.getOrElse(journal.mood) { "😐" },
                        style = MaterialTheme.typography.headlineMedium,
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = journal.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${DateUtils.formatDate(journal.entryDate)} ${DateUtils.formatWeekday(journal.entryDate)}",
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            if (journal.content.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = journal.content,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    if (showDeleteDialog) {
        ConfirmDialog(
            title = "删除日记",
            message = "确定要删除「${journal.title}」吗？此操作不可撤销。",
            confirmText = "删除",
            onConfirm = {
                onLongClick()
                showDeleteDialog = false
            },
            onDismiss = { showDeleteDialog = false },
        )
    }
}

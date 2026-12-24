package com.example.ui.bookmarks

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FillWidth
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkRemove
import androidx.compose.material.icons.filled.EmptyArchive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.ui.KolabViewModel
import com.example.ui.theme.Accent
import com.example.ui.theme.CardBackground
import com.example.ui.theme.DividerBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import coil.compose.rememberImagePainter
import com.example.data.local.CachedBookmark
import com.example.data.local.CachedPost

@Composable
fun BookmarksScreen(viewModel: KolabViewModel) {
    val context = LocalContext.current
    val userId = viewModel.currentUserId
    val bookmarks by viewModel.bookmarks.collectAsState(emptyList())
    val showingEmpty = bookmarks.isEmpty()

    LaunchedEffect(Unit) {
        viewModel.loadBookmarks(userId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Bookmarks", style = androidx.compose.material3.TextStyle(fontWeight = androidx.compose.material3.FontWeight.Bold, color = PureWhite)) },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(containerColor = androidx.compose.material3.Color(0xFF020617)),
                elevation = 4.dp
            )
        },
        snackbarHost = { SnackbarHost(hostState = viewModel.snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(androidx.compose.ui.graphics.Color(0xFF020617))
        ) {
            if (showingEmpty) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp)
                        .verticalArrangement(Arrangement.Center)
                        .horizontalAlignment(Alignment.CenterHorizontally)
                ) {
                    Icon(
                        imageVector = Icons.Default.EmptyArchive,
                        contentDescription = "No bookmarks",
                        modifier = Modifier.size(64.dp),
                        tint = androidx.compose.material3.Color(0xFF64748B)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No bookmarks yet",
                        style = androidx.compose.material3.TextStyle(
                            fontSize = 18.sp,
                            fontWeight = androidx.compose.material3.FontWeight.Medium,
                            color = PureWhite
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Bookmark posts you love to find them here later.",
                        style = androidx.compose.material3.TextStyle(
                            fontSize = 14.sp,
                            color = TextMuted
                        )
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = bookmarks,
                        key = { it.postId }
                    ) { bookmark ->
                        BookmarkRow(
                            bookmark = bookmark,
                            onBookmarkRemoved = { viewModel.removeBookmark(userId, it.postId) },
                            onPostClicked = { /* navigate to post detail */ }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BookmarkRow(
    bookmark: CachedBookmark,
    onBookmarkRemoved: () -> Unit,
    onPostClicked: () -> Unit
) {
    val isRemoved by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onPostClicked() },
        verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically
    ) {
        // Placeholder thumbnail
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(androidx.compose.material3.Color(0xFF1E293B))
        ) {
            Icon(
                imageVector = Icons.Default.Bookmark,
                contentDescription = "Bookmark",
                modifier = Modifier.align(alignment = androidx.compose.ui.Alignment.Center),
                tint = Accent
            )
        }

        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "Saved post",
                style = androidx.compose.material3.TextStyle(
                    fontSize = 14.sp,
                    fontWeight = androidx.compose.material3.FontWeight.Medium,
                    color = PureWhite
                ),
                maxLines = 1
            )
            Spacer(modifier = androidx.compose.foundation.layout.height(4.dp))
            Text(
                text = "Bookmarked post • Tap to view",
                style = androidx.compose.material3.TextStyle(
                    fontSize = 12.sp,
                    color = TextMuted
                ),
                maxLines = 2
            )
        }

        IconButton(
            onClick = {
                onBookmarkRemoved()
            },
            modifier = Modifier.align(alignment = androidx.compose.foundation.layout.Alignment.CenterVertically)
        ) {
            Icon(
                imageVector = Icons.Default.BookmarkRemove,
                contentDescription = "Remove bookmark",
                tint = androidx.compose.material3.Color(0xFFEF4444)
            )
        }
    }
}

package com.example.ui.bookmarks
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.ui.KolabViewModel
import com.example.ui.theme.Accent
import com.example.ui.theme.CardBackground
import com.example.ui.theme.DividerBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.data.local.CachedBookmark
import com.example.data.local.CachedPost

@OptIn(ExperimentalMaterial3Api::class)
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
                title = { Text(text = "Bookmarks", style = TextStyle(fontWeight = FontWeight.Bold, color = PureWhite)) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF020617))
            )
        },
        snackbarHost = { SnackbarHost(hostState = viewModel.snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFF020617))
        ) {
            if (showingEmpty) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp)
                        .padding(top = 80.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.BookmarkBorder,
                        contentDescription = "No bookmarks",
                        modifier = Modifier.size(64.dp),
                        tint = Color(0xFF64748B)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No bookmarks yet",
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = PureWhite
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Bookmark posts you love to find them here later.",
                        style = TextStyle(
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
                            onBookmarkRemoved = { viewModel.toggleBookmark(userId, bookmark.postId, true) },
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
        verticalAlignment = Alignment.CenterVertically
    ) {
        val post = com.example.data.DemoData.feedPosts.firstOrNull { it.id == bookmark.postId }
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF1E293B))
        ) {
            coil.compose.SubcomposeAsyncImage(
                model = post?.imageUrl ?: com.example.data.DemoData.photo(0),
                contentDescription = "Bookmarked Frame",
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = { androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.size(20.dp)) }
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = post?.author ?: "Saved post",
                style = TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = PureWhite
                ),
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = post?.description ?: "Bookmarked Frame - tap to view",
                style = TextStyle(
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
            modifier = Modifier.align(alignment = Alignment.CenterVertically)
        ) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Remove bookmark",
                tint = Color(0xFFEF4444)
            )
        }
    }
}

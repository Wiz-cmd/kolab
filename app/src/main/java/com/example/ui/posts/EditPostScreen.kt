package com.example.ui.posts

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.KolabViewModel
import com.example.ui.theme.Accent
import com.example.ui.theme.CardBackground
import com.example.ui.theme.DividerBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

@Composable
fun EditPostScreen(
    viewModel: KolabViewModel,
    postId: String,
    initialDescription: String,
    onSave: (String) -> Unit,
    onCancel: () -> Unit
) {
    var description by remember { mutableStateOf(initialDescription) }
    var isSaving by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Edit Post", style = androidx.compose.material3.TextStyle(fontWeight = androidx.compose.material3.FontWeight.Bold, color = PureWhite)) },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(containerColor = androidx.compose.ui.graphics.Color(0xFF020617)),
                navigationIcon = {
                    IconButton(onClick = { onCancel() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = PureWhite
                        )
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            if (description.isNotBlank()) {
                                isSaving = true
                                onSave(description)
                                isSaving = false
                            }
                        },
                        enabled = description.isNotBlank() && !isSaving,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSaving) androidx.compose.ui.graphics.Color(0xFF334155) else Accent,
                            contentColor = PureWhite
                        )
                    ) {
                        if (isSaving) {
                            androidx.compose.material3.CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = PureWhite,
                                modifier = androidx.compose.ui.Modifier.size(16.dp)
                            )
                        } else {
                            Text(text = "Save")
                        }
                    }
                },
                elevation = 4.dp
            )
        },
        snackbarHost = { androidx.compose.material3.SnackbarHost(hostState = viewModel.snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(androidx.compose.ui.graphics.Color(0xFF020617))
        ) {
            Text(
                text = "Caption",
                style = androidx.compose.material3.TextStyle(
                    fontSize = 14.sp,
                    fontWeight = androidx.compose.material3.FontWeight.Medium,
                    color = PureWhite
                ),
                modifier = Modifier.padding(top = 16.dp, start = 20.dp, end = 20.dp)
            )
            Spacer(modifier = androidx.compose.foundation.layout.height(8.dp))

            TextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(text = "Write a caption...", color = TextMuted) },
                colors = androidx.compose.material3.TextFieldDefaults.textFieldColors(
                    backgroundColor = CardBackground,
                    focusedBackgroundColor = CardBackground,
                    unfocusedBackgroundColor = CardBackground
                ),
                singleLine = false,
                maxLines = 5,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(120.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Changes will be visible to your followers immediately.",
                style = androidx.compose.material3.TextStyle(
                    fontSize = 12.sp,
                    color = TextMuted
                ),
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }
    }
}

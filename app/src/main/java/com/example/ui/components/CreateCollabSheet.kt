package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.KolabViewModel
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DividerBorder
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurfaceContainerHigh
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCollabSheet(
    viewModel: KolabViewModel,
    onDismiss: () -> Unit,
    onOpenFrameCamera: () -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedMode by remember { mutableStateOf("collab_call") } // "collab_call", "studio_space", "portfolio_item"
    var titleOrLocation by remember { mutableStateOf("Braamfontein, JHB") }
    var description by remember { mutableStateOf("") }
    var customImageUrl by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DarkSurface,
        scrimColor = PureBlack.copy(alpha = 0.7f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .testTag("create_collab_modal_sheet")
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Create or Collab",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Primary entry: capture a photo/video Frame with live Looks.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceContainerHigh)
                    .border(1.dp, DividerBorder, RoundedCornerShape(14.dp))
                    .clickable {
                        onDismiss()
                        onOpenFrameCamera()
                    }
                    .padding(14.dp)
                    .testTag("create_frame_entry"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PureWhite),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.CameraAlt,
                        contentDescription = null,
                        tint = PureBlack,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Share a Frame",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                    Text(
                        text = "Photo or video with a look",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
                Text(
                    text = "Open",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Mode Selector Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CreationModeChip(
                    label = "Collab Call",
                    icon = Icons.Default.Handshake,
                    isSelected = selectedMode == "collab_call",
                    onClick = { selectedMode = "collab_call" }
                )
                CreationModeChip(
                    label = "Studio Space",
                    icon = Icons.Default.Domain,
                    isSelected = selectedMode == "studio_space",
                    onClick = { selectedMode = "studio_space" }
                )
                CreationModeChip(
                    label = "Portfolio",
                    icon = Icons.Default.PhotoLibrary,
                    isSelected = selectedMode == "portfolio_item",
                    onClick = { selectedMode = "portfolio_item" }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (selectedMode == "portfolio_item") {
                Text(
                    text = "Project Image URL",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PureWhite
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = customImageUrl,
                    onValueChange = { customImageUrl = it },
                    placeholder = { Text("https://...", color = TextMuted) },
                    modifier = Modifier.fillMaxWidth().testTag("portfolio_image_url_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceContainerHigh,
                        unfocusedContainerColor = SurfaceContainerHigh,
                        focusedBorderColor = PureWhite,
                        unfocusedBorderColor = DividerBorder,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        val img = customImageUrl.trim()
                        if (img.isBlank()) {
                            viewModel.showNotification("Add an image URL to publish portfolio work")
                        } else {
                            viewModel.addPortfolioImage(img)
                            onDismiss()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("publish_portfolio_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PureWhite,
                        contentColor = PureBlack
                    )
                ) {
                    Text(
                        text = "Add to Portfolio Grid",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureBlack
                    )
                }
            } else {
                // Location / Area
                Text(
                    text = if (selectedMode == "collab_call") "Location / Neighborhood" else "Studio Location",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PureWhite
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = titleOrLocation,
                    onValueChange = { titleOrLocation = it },
                    placeholder = { Text("e.g. Rosebank, Johannesburg", color = TextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceContainerHigh,
                        unfocusedContainerColor = SurfaceContainerHigh,
                        focusedBorderColor = PureWhite,
                        unfocusedBorderColor = DividerBorder,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Post Content
                Text(
                    text = if (selectedMode == "collab_call") "What are you looking for?" else "Studio Description & Specs",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PureWhite
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    placeholder = {
                        Text(
                            if (selectedMode == "collab_call")
                                "e.g. Looking for a stylist and MUA for a 90s aesthetic editorial shoot..."
                            else
                                "e.g. 120sqm cyclorama wall, Profoto lighting kits, makeup vanity available...",
                            color = TextMuted
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(110.dp).testTag("create_post_description_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceContainerHigh,
                        unfocusedContainerColor = SurfaceContainerHigh,
                        focusedBorderColor = PureWhite,
                        unfocusedBorderColor = DividerBorder,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite
                    ),
                    maxLines = 4
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Image URL (optional)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PureWhite
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = customImageUrl,
                    onValueChange = { customImageUrl = it },
                    placeholder = { Text("https://...", color = TextMuted) },
                    modifier = Modifier.fillMaxWidth().testTag("create_post_image_url_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceContainerHigh,
                        unfocusedContainerColor = SurfaceContainerHigh,
                        focusedBorderColor = PureWhite,
                        unfocusedBorderColor = DividerBorder,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        val text = description.trim()
                        if (text.isBlank()) {
                            viewModel.showNotification("Add a description before publishing")
                        } else {
                            viewModel.createNewPost(
                                author = viewModel.currentUserName.value,
                                location = titleOrLocation.ifBlank { "Johannesburg" },
                                description = text,
                                imageUrl = customImageUrl.trim(),
                                isStudio = selectedMode == "studio_space"
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("publish_post_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PureWhite,
                        contentColor = PureBlack
                    )
                ) {
                    Text(
                        text = "Post to Creative Network",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureBlack
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

@Composable
private fun CreationModeChip(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgBrush = if (isSelected) {
        androidx.compose.ui.graphics.Brush.linearGradient(
            colors = listOf(PureWhite, Color(0xFFEEEEEE))
        )
    } else {
        androidx.compose.ui.graphics.Brush.linearGradient(
            colors = listOf(Color(0x30FFFFFF), Color(0x12FFFFFF))
        )
    }

    val borderBrush = if (isSelected) {
        androidx.compose.ui.graphics.Brush.linearGradient(
            colors = listOf(Color(0xFFFFFFFF), Color(0xDDFFFFFF))
        )
    } else {
        androidx.compose.ui.graphics.Brush.linearGradient(
            colors = listOf(Color(0x50FFFFFF), Color(0x15FFFFFF))
        )
    }

    val textColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (isSelected) PureBlack else PureWhite,
        animationSpec = androidx.compose.animation.core.tween(250),
        label = "modeTextColor"
    )

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bgBrush)
            .border(1.dp, borderBrush, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = textColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }
    }
}

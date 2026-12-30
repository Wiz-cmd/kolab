package com.example.ui.profile

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.SubcomposeAsyncImage
import com.example.data.ActiveDeal
import com.kolab.data.api.dto.ProfileViewerResponse
import com.example.ui.AuthStep
import com.example.ui.KolabViewModel
import com.example.ui.NavigationTab
import com.example.ui.ProfileSubTab
import com.example.ui.components.KolabPortfolioGridSkeleton
import com.example.ui.components.ShimmerBlock
import com.example.ui.components.WithdrawDialog
import com.example.ui.components.kolabClickable
import com.example.ui.theme.Accent
import com.example.ui.theme.AccentBorder
import com.example.ui.theme.AccentSoft
import com.example.ui.bookmarks.BookmarksScreen
import com.example.ui.theme.AccentText
import com.example.ui.theme.CardBackground
import com.example.ui.theme.DividerBorder
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StarGold
import com.example.ui.theme.SurfaceContainerHigh
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrendGreen

private const val PRIVACY_POLICY_URL = "https://wiz-cmd.github.io/kolab/legal/privacy.html"
private const val TERMS_OF_SERVICE_URL = "https://wiz-cmd.github.io/kolab/legal/terms.html"

@Composable
fun ProfileScreen(
    viewModel: KolabViewModel,
    onOpenChat: (String) -> Unit = {}
) {
    val profileSubTab by viewModel.profileSubTab.collectAsState()
    val availableBalance by viewModel.availableBalance.collectAsState()
    val activeDeals by viewModel.activeDeals.collectAsState()
    val userPortfolio by viewModel.userPortfolio.collectAsState()
    val portfolioLoading by viewModel.portfolioLoading.collectAsState()
    val showWithdrawDialog by viewModel.showWithdrawDialog.collectAsState()
    val userName by viewModel.currentUserName.collectAsState()
    val isGuest by viewModel.isGuestMode.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val profileViewers by viewModel.profileViewers.collectAsState()
    val bookmarks by viewModel.bookmarks.collectAsState(emptyList())
    var showSecurity by remember { mutableStateOf(false) }

    val profileStrength = remember(currentUser) {
        val u = currentUser
        if (u == null) {
            0
        } else {
            listOf(
                u.avatar.isNotBlank(),
                u.bio.isNotBlank(),
                u.rate.isNotBlank(),
                u.isVerified,
                u.postsCount > 0,
                u.availableForCollab
            ).count { it } * 100 / 6
        }
    }

    if (isGuest && !viewModel.isDemoMode()) {
        GuestProfileScreen(viewModel)
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        if (showSecurity) {
            SecurityScreen(
                viewModel = viewModel,
                onBack = { showSecurity = false }
            )
            return@Box
        }

        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar with Sub-Tab Toggle
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureBlack)
                    .zIndex(10f)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Kolab",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )

                    // Sub-tab Segmented Control (Glassmorphic)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                androidx.compose.ui.graphics.Brush.linearGradient(
                                    colors = listOf(Color(0x35FFFFFF), Color(0x12FFFFFF))
                                )
                            )
                            .border(
                                1.dp,
                                androidx.compose.ui.graphics.Brush.linearGradient(
                                    colors = listOf(Color(0x50FFFFFF), Color(0x15FFFFFF))
                                ),
                                RoundedCornerShape(22.dp)
                            )
                            .padding(4.dp)
                    ) {
                        Row {
                            val isStudio = profileSubTab == ProfileSubTab.MY_STUDIO
                            val studioBg = if (isStudio) {
                                androidx.compose.ui.graphics.Brush.linearGradient(
                                    colors = listOf(PureWhite, Color(0xFFE8E8E8))
                                )
                            } else {
                                androidx.compose.ui.graphics.Brush.linearGradient(
                                    colors = listOf(Color.Transparent, Color.Transparent)
                                )
                            }

                            val studioTextColor by androidx.compose.animation.animateColorAsState(
                                targetValue = if (isStudio) PureBlack else TextSecondary,
                                animationSpec = androidx.compose.animation.core.tween(250),
                                label = "studioTextColor"
                            )

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(studioBg)
                                    .clickable { viewModel.setProfileSubTab(ProfileSubTab.MY_STUDIO) }
                                    .padding(horizontal = 14.dp, vertical = 7.dp)
                                    .testTag("subtab_my_studio")
                            ) {
                                Text(
                                    text = "My Studio",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = studioTextColor
                                )
                            }

                            val isPublic = profileSubTab == ProfileSubTab.PUBLIC_PROFILE
                            val publicBg = if (isPublic) {
                                androidx.compose.ui.graphics.Brush.linearGradient(
                                    colors = listOf(PureWhite, Color(0xFFE8E8E8))
                                )
                            } else {
                                androidx.compose.ui.graphics.Brush.linearGradient(
                                    colors = listOf(Color.Transparent, Color.Transparent)
                                )
                            }

                            val publicTextColor by androidx.compose.animation.animateColorAsState(
                                targetValue = if (isPublic) PureBlack else TextSecondary,
                                animationSpec = androidx.compose.animation.core.tween(250),
                                label = "publicTextColor"
                            )

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(publicBg)
                                    .clickable { viewModel.setProfileSubTab(ProfileSubTab.PUBLIC_PROFILE) }
                                    .padding(horizontal = 14.dp, vertical = 7.dp)
                                    .testTag("subtab_public_profile")
                            ) {
                                Text(
                                    text = "Public View",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = publicTextColor
                                )
                            }

                            val isBookmarks = profileSubTab == ProfileSubTab.BOOKMARKS
                            val bookmarksBg = if (isBookmarks) {
                                androidx.compose.ui.graphics.Brush.linearGradient(
                                    colors = listOf(PureWhite, Color(0xFFE8E8E8))
                                )
                            } else {
                                androidx.compose.ui.graphics.Brush.linearGradient(
                                    colors = listOf(Color.Transparent, Color.Transparent)
                                )
                            }

                            val bookmarksTextColor by androidx.compose.animation.animateColorAsState(
                                targetValue = if (isBookmarks) PureBlack else TextSecondary,
                                animationSpec = androidx.compose.animation.core.tween(250),
                                label = "bookmarksTextColor"
                            )

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(bookmarksBg)
                                    .clickable { viewModel.setProfileSubTab(ProfileSubTab.BOOKMARKS) }
                                    .padding(horizontal = 14.dp, vertical = 7.dp)
                                    .testTag("subtab_bookmarks")
                            ) {
                                Text(
                                    text = "Bookmarks",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = bookmarksTextColor
                                )
                            }
                        }
                    }

                        IconButton(
                            onClick = { showSecurity = true },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(SurfaceContainerHigh)
                                .border(1.dp, DividerBorder, CircleShape)
                                .testTag("open_security_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Security",
                                tint = PureWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = DividerBorder, thickness = 1.dp)

            Box(modifier = Modifier.fillMaxSize()) {
            androidx.compose.animation.AnimatedContent(
                targetState = profileSubTab,
                transitionSpec = {
                    (androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(300)) +
                     androidx.compose.animation.slideInHorizontally(androidx.compose.animation.core.tween(300)) { if (targetState == ProfileSubTab.PUBLIC_PROFILE) it / 3 else -it / 3 })
                    .togetherWith(
                        androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(200))
                    )
                },
                label = "ProfileSubTabAnimation"
            ) { subTab ->
                if (subTab == ProfileSubTab.MY_STUDIO) {
                    MyStudioView(
                        userName = userName,
                        balance = availableBalance,
                        activeDeals = activeDeals,
                        portfolio = userPortfolio,
                        portfolioLoading = portfolioLoading,
                        profileStrength = profileStrength,
                        profileViewers = profileViewers,
                        onWithdraw = { viewModel.openWithdrawDialog() },
                        onAddPortfolio = { viewModel.openCreateSheet() },
                        onSignOut = { viewModel.signOut() },
                        onDeleteAccount = { viewModel.deleteAccount() },
                        onOpenChat = onOpenChat
                    )
                } else if (subTab == ProfileSubTab.BOOKMARKS) {
                    BookmarksScreen(viewModel = viewModel)
                } else {
                    PublicProfileView(
                        userName = userName,
                        portfolio = userPortfolio,
                        portfolioLoading = portfolioLoading
                    )
                }
            }
            }
        }

        if (showWithdrawDialog) {
            WithdrawDialog(
                balance = availableBalance,
                viewModel = viewModel,
                onDismiss = { viewModel.closeWithdrawDialog() }
            )
        }
    }

@Composable
private fun ProfileStrengthCard(strength: Int) {
    val label = when {
        strength >= 85 -> "Standout profile"
        strength >= 60 -> "Looking strong"
        strength >= 35 -> "Almost there"
        else -> "Build your profile"
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(listOf(AccentSoft, CardBackground)))
            .border(1.5.dp, AccentBorder, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Profile strength", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary, modifier = Modifier.weight(1f))
            Text("$strength%", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AccentText)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Box(modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(SurfaceContainerHigh)) {
            Box(modifier = Modifier.fillMaxWidth(strength / 100f).height(8.dp).clip(RoundedCornerShape(4.dp)).background(Accent))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(label, fontSize = 12.sp, color = TextSecondary)
    }
}

@Composable
private fun ProfileViewersCard(viewers: List<ProfileViewerResponse>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CardBackground)
            .border(1.dp, DividerBorder, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Text("Who viewed your profile", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PureWhite)
        Spacer(modifier = Modifier.height(10.dp))
        viewers.take(5).forEach { viewer ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(30.dp).clip(CircleShape).background(SurfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) { Text(viewer.name.take(1), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PureWhite) }
                Spacer(modifier = Modifier.width(10.dp))
                Text(viewer.name.ifBlank { "Kolab member" }, fontSize = 12.sp, color = TextPrimary, modifier = Modifier.weight(1f))
                Text("${viewer.visits} views", fontSize = 11.sp, color = TextSecondary)
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun MyStudioView(
    userName: String,
    balance: Double,
    activeDeals: List<ActiveDeal>,
    portfolio: List<String>,
    portfolioLoading: Boolean,
    profileStrength: Int,
    profileViewers: List<ProfileViewerResponse>,
    onWithdraw: () -> Unit,
    onAddPortfolio: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    onOpenChat: (String) -> Unit
) {
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("my_studio_lazy_column"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Creator Header Card
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(SurfaceContainerHigh)
                        .border(2.dp, AccentBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = userName.take(1).uppercase(),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = userName,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                    Text(
                        text = "Creative Studio & Payouts",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }
            }
        }

        item {
            ProfileStrengthCard(strength = profileStrength)
        }

        if (profileViewers.isNotEmpty()) {
            item {
                ProfileViewersCard(viewers = profileViewers)
            }
        }

        // Available Balance Card (Image 9.png)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(CardBackground)
                    .border(1.dp, DividerBorder, RoundedCornerShape(20.dp))
                    .padding(20.dp)
                    .testTag("studio_balance_card")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Available Balance",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "R %,.2f".format(balance),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = onWithdraw,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("withdraw_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PureWhite,
                            contentColor = PureBlack
                        )
                    ) {
                        Text(
                            text = "Withdraw Funds",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = PureBlack
                        )
                    }
                }
            }
        }

        // Active Deals Section (Image 9.png)
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Active Deals",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                    Text(
                        text = "${activeDeals.size} active",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    activeDeals.forEach { deal ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(CardBackground)
                                .border(1.dp, DividerBorder, RoundedCornerShape(16.dp))
                                .clickable { onOpenChat(deal.id) }
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(SurfaceContainerHigh),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (deal.iconType == "headphones") Icons.Default.Headphones else Icons.Default.CameraAlt,
                                            contentDescription = deal.type,
                                            tint = PureWhite,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = deal.campaign,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = PureWhite
                                        )
                                        Text(
                                            text = deal.type,
                                            fontSize = 12.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(SurfaceContainerHigh)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = deal.status,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (deal.status == "In Progress") StarGold else PureWhite
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = deal.amount,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Open chat",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = StarGold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Portfolio Grid (Image 9.png)
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Portfolio Grid",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                    Text(
                        text = "+ Add Work",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite,
                        modifier = Modifier.clickable(onClick = onAddPortfolio)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 3-column Grid
                if (portfolioLoading && portfolio.isEmpty()) {
                    KolabPortfolioGridSkeleton(rows = 3)
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        portfolio.chunked(3).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { imgUrl ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(SurfaceContainerHigh)
                                    ) {
                                        SubcomposeAsyncImage(
                                            model = imgUrl,
                                            contentDescription = "Portfolio item",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                            loading = {
                                                ShimmerBlock(
                                                    modifier = Modifier.fillMaxSize(),
                                                    shape = RoundedCornerShape(0.dp)
                                                )
                                            }
                                        )
                                    }
                                }
                                if (rowItems.size < 3) {
                                    repeat(3 - rowItems.size) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(SurfaceContainerHigh)
                                                .kolabClickable(onClick = onAddPortfolio),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = "Add image",
                                                tint = TextSecondary,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Legal links
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardBackground)
                    .border(1.dp, DividerBorder, RoundedCornerShape(14.dp))
            ) {
                LegalRow(
                    icon = Icons.Default.Lock,
                    label = "Privacy Policy",
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_POLICY_URL)))
                    }
                )
                HorizontalDivider(color = DividerBorder)
                LegalRow(
                    icon = Icons.Default.Description,
                    label = "Terms of Service",
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(TERMS_OF_SERVICE_URL)))
                    }
                )
            }
        }

        // Sign Out Section
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardBackground)
                    .border(1.dp, DividerBorder, RoundedCornerShape(14.dp))
                    .clickable(onClick = onSignOut)
                    .padding(16.dp)
                    .testTag("sign_out_button")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = "Sign Out",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Sign Out",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary
                    )
                }
            }
        }

        // Delete account (destructive, bottom of the screen)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardBackground)
                    .border(1.dp, DividerBorder, RoundedCornerShape(14.dp))
                    .clickable { showDeleteDialog = true }
                    .padding(16.dp)
                    .testTag("delete_account_button")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Account",
                        tint = DangerRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Delete Account",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DangerRed
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(72.dp))
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete account?") },
            text = {
                Text(
                    "This permanently deletes your profile, portfolio and personal data, and signs you out. " +
                        "Deals and payments you already took part in are kept in anonymised form for accounting " +
                        "and legal reasons. This cannot be undone."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteAccount()
                    }
                ) {
                    Text("Delete", color = DangerRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = CardBackground,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary
        )
    }
}

private val DangerRed = Color(0xFFE5484D)

@Composable
private fun GuestProfileScreen(viewModel: KolabViewModel) {
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .statusBarsPadding()
            .testTag("guest_profile"),
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 32.dp)
    ) {
        item {
            Text(
                text = "Guest",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = PureWhite
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "You're browsing Kolab without an account. Sign in to book creatives, message people and manage your work.",
                fontSize = 14.sp,
                color = TextSecondary,
                lineHeight = 20.sp
            )
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { viewModel.setAuthStep(AuthStep.LOGIN) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("guest_sign_in_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PureWhite)
            ) {
                Text("Sign in", color = PureBlack, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { viewModel.setAuthStep(AuthStep.SIGN_UP) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("guest_create_account_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SurfaceContainerHigh)
            ) {
                Text("Create an account", color = PureWhite, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }
        }

        item {
            Spacer(modifier = Modifier.height(28.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardBackground)
                    .border(1.dp, DividerBorder, RoundedCornerShape(14.dp))
                    .padding(18.dp)
            ) {
                Text(
                    text = "With an account you can",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PureWhite
                )
                Spacer(modifier = Modifier.height(12.dp))
                GuestBenefit("Send collaboration requests and book creatives")
                GuestBenefit("Chat securely and track deals and payments")
                GuestBenefit("Publish work, follow creatives and check in at hotspots")
            }
        }

        item {
            Spacer(modifier = Modifier.height(20.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardBackground)
                    .border(1.dp, DividerBorder, RoundedCornerShape(14.dp))
            ) {
                LegalRow(
                    icon = Icons.Default.Lock,
                    label = "Privacy Policy",
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_POLICY_URL)))
                    }
                )
                HorizontalDivider(color = DividerBorder)
                LegalRow(
                    icon = Icons.Default.Description,
                    label = "Terms of Service",
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(TERMS_OF_SERVICE_URL)))
                    }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(20.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { viewModel.selectTab(NavigationTab.HOME) }
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Keep browsing",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun GuestBenefit(text: String) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = TrendGreen,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(text = text, fontSize = 13.sp, color = TextSecondary)
    }
}

@Composable
private fun LegalRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "\u203A",
            fontSize = 18.sp,
            color = TextMuted
        )
    }
}

@Composable
private fun PublicProfileView(
    userName: String,
    portfolio: List<String>,
    portfolioLoading: Boolean
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("public_profile_lazy_column"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(CardBackground)
                    .border(1.dp, DividerBorder, RoundedCornerShape(20.dp))
                    .padding(20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                            .background(SurfaceContainerHigh)
                            .border(2.dp, PureWhite, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = userName.take(1).uppercase(),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = userName,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                }
            }
        }

        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Portfolio",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite
                )

                Spacer(modifier = Modifier.height(10.dp))

                if (portfolioLoading && portfolio.isEmpty()) {
                    KolabPortfolioGridSkeleton(rows = 2)
                } else if (portfolio.isEmpty()) {
                    Text(
                        text = "No portfolio work yet.",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        portfolio.chunked(3).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { img ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(SurfaceContainerHigh)
                                    ) {
                                        SubcomposeAsyncImage(
                                            model = img,
                                            contentDescription = "Portfolio item",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                            loading = {
                                                ShimmerBlock(
                                                    modifier = Modifier.fillMaxSize(),
                                                    shape = RoundedCornerShape(0.dp)
                                                )
                                            }
                                        )
                                    }
                                }
                                if (rowItems.size < 3) {
                                    repeat(3 - rowItems.size) {
                                        Box(modifier = Modifier.weight(1f).aspectRatio(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(72.dp))
        }
    }
}

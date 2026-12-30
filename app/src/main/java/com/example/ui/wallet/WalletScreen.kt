package com.example.ui.wallet
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.foundation.border
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowBack

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import com.example.ui.KolabViewModel
import com.example.ui.theme.Accent
import com.example.ui.theme.CardBackground
import com.example.ui.theme.DividerBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(
    viewModel: KolabViewModel,
    onWithdraw: () -> Unit,
    onTransactionTap: (String) -> Unit
) {
    val balance by viewModel.availableBalance.collectAsState(0.0)
    var showWithdrawDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Wallet", style = TextStyle(fontWeight = FontWeight.Bold, color = PureWhite)) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF020617)),
                navigationIcon = {
                    IconButton(onClick = { /* navigate back */ }) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = PureWhite
                        )
                    }
                }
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
            // Balance Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .padding(horizontal = 20.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF1E293B),
                                Color(0xFF0F172A)
                            )
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .border(1.dp, DividerBorder, RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Available Balance",
                            style = TextStyle(
                                fontSize = 14.sp,
                                color = TextMuted
                            )
                        )
                        Icon(
                            imageVector = Icons.Filled.AccountBalanceWallet,
                            contentDescription = "Wallet",
                            tint = Accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = String.format("R %.2f", balance),
                        style = TextStyle(
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { onWithdraw() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Accent,
                            contentColor = PureWhite
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Withdraw Funds")
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Transaction History
            Text(
                text = "Recent Transactions",
                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite
                ),
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 12.dp)
            )

            // Placeholder transaction list - in production this would come from backend
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                TransactionRow(
                    title = "Collab Payment — Summer Shoot",
                    subtitle = "Brand: Cape Town Apparel",
                    amount = "+R2,400.00",
                    amountColor = Color(0xFF22C55E),
                    status = "Completed"
                )
                TransactionRow(
                    title = "Platform Fee Deduction",
                    subtitle = "20% service fee",
                    amount = "-R600.00",
                    amountColor = Color(0xFFF59E0B),
                    status = "Completed"
                )
                TransactionRow(
                    title = "Withdrawal to Bank",
                    subtitle = "Standard Bank • ••• 4242",
                    amount = "-R1,000.00",
                    amountColor = Color(0xFFEF4444),
                    status = "Processing"
                )
            }
        }
    }
}

@Composable
private fun TransactionRow(
    title: String,
    subtitle: String,
    amount: String,
    amountColor: Color,
    status: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .clickable { /* onTransactionTap */ },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = title,
                style = TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = PureWhite
                )
            )
            Text(
                text = subtitle,
                style = TextStyle(
                    fontSize = 12.sp,
                    color = TextMuted
                )
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Column(
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = amount,
                style = TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = amountColor
                )
            )
            Text(
                text = status,
                style = TextStyle(
                    fontSize = 11.sp,
                    color = TextMuted
                )
            )
        }
    }
}

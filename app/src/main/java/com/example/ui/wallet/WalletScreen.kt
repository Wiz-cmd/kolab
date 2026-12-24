package com.example.ui.wallet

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
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
                title = { Text(text = "Wallet", style = androidx.compose.material3.TextStyle(fontWeight = androidx.compose.material3.FontWeight.Bold, color = PureWhite)) },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(containerColor = androidx.compose.ui.graphics.Color(0xFF020617)),
                navigationIcon = {
                    IconButton(onClick = { /* navigate back */ }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = PureWhite
                        )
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
            // Balance Card
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .padding(horizontal = 20.dp)
                    .background(
                        androidx.compose.ui.graphics.Brush.linearGradient(
                            colors = listOf(
                                androidx.compose.ui.graphics.Color(0xFF1E293B),
                                androidx.compose.ui.graphics.Color(0xFF0F172A)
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
                            style = androidx.compose.material3.TextStyle(
                                fontSize = 14.sp,
                                color = TextMuted
                            )
                        )
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = "Wallet",
                            tint = Accent,
                            modifier = androidx.compose.ui.Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = androidx.compose.foundation.layout.height(8.dp))
                    Text(
                        text = "R ${balance.toString().takeWhile { it != '.' }}${balance.toString().substringIfLength(balance.toString().indexOf('.') + 1, minOf(3, balance.toString().length - balance.toString().indexOf('.') - 1) + balance.toString().indexOf('.') + 1)}",
                        style = androidx.compose.material3.TextStyle(
                            fontSize = 32.sp,
                            fontWeight = androidx.compose.material3.FontWeight.Bold,
                            color = PureWhite
                        )
                    )
                    Spacer(modifier = androidx.compose.foundation.layout.height(16.dp))
                    Button(
                        onClick = { onWithdraw() },
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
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
                style = androidx.compose.material3.TextStyle(
                    fontSize = 18.sp,
                    fontWeight = androidx.compose.material3.FontWeight.Bold,
                    color = PureWhite
                ),
                modifier = Modifier.padding(horizontal = 20.dp, bottom = 12.dp)
            )

            // Placeholder transaction list - in production this would come from backend
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                TransactionRow(
                    title = "Collab Payment — Summer Shoot",
                    subtitle = "Brand: Cape Town Apparel",
                    amount = "+R2,400.00",
                    amountColor = androidx.compose.material3.Color(0xFF22C55E),
                    status = "Completed"
                )
                TransactionRow(
                    title = "Platform Fee Deduction",
                    subtitle = "20% service fee",
                    amount = "-R600.00",
                    amountColor = androidx.compose.material3.Color(0xFFF59E0B),
                    status = "Completed"
                )
                TransactionRow(
                    title = "Withdrawal to Bank",
                    subtitle = "Standard Bank • ••• 4242",
                    amount = "-R1,000.00",
                    amountColor = androidx.compose.material3.Color(0xFFEF4444),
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
        verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = title,
                style = androidx.compose.material3.TextStyle(
                    fontSize = 14.sp,
                    fontWeight = androidx.compose.material3.FontWeight.Medium,
                    color = PureWhite
                )
            )
            Text(
                text = subtitle,
                style = androidx.compose.material3.TextStyle(
                    fontSize = 12.sp,
                    color = TextMuted
                )
            )
        }

        androidx.compose.foundation.layout.Spacer(modifier = Modifier.weight(1f))

        Column(
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = amount,
                style = androidx.compose.material3.TextStyle(
                    fontSize = 14.sp,
                    fontWeight = androidx.compose.material3.FontWeight.Bold,
                    color = amountColor
                )
            )
            Text(
                text = status,
                style = androidx.compose.material3.TextStyle(
                    fontSize = 11.sp,
                    color = TextMuted
                )
            )
        }
    }
}

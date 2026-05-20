package com.nadeem.kfcapp.ui.screens.checkout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nadeem.kfcapp.ui.theme.KFCRed
import kotlin.random.Random

@Composable
fun OrderSuccessScreen(onBackToMenu: () -> Unit) {
    val orderId = remember { "KFC${Random.nextInt(10000, 99999)}" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(KFCRed.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.CheckCircle,
                contentDescription = null,
                tint = KFCRed,
                modifier = Modifier.size(80.dp)
            )
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "Order Placed!",
            fontWeight = FontWeight.Black,
            fontSize = 28.sp,
            color = Color.Black
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Your order has been confirmed",
            fontSize = 16.sp,
            color = Color.DarkGray,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFF5F5F5))
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Order ID", fontSize = 12.sp, color = Color.DarkGray)
                Text(
                    orderId,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = KFCRed
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "Estimated delivery: 30-45 minutes",
            fontSize = 14.sp,
            color = Color.Gray
        )
        Spacer(Modifier.height(48.dp))
        Button(
            onClick = onBackToMenu,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = KFCRed)
        ) {
            Text("Back to Menu", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

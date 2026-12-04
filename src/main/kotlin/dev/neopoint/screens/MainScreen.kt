package dev.neopoint.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.neopoint.theme.AppCard
import dev.neopoint.theme.AppTheme

@Composable
fun MainScreen(onUserClick: () -> Unit, onAdminClick: () -> Unit) {
    val c = AppTheme.colors

    Box(
        modifier = Modifier.fillMaxSize().background(c.background),
        contentAlignment = Alignment.Center
    ) {
        AppCard(
            modifier = Modifier.width(420.dp).padding(16.dp),
            cornerRadius = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("НеоТочка", fontSize = 32.sp, fontWeight = FontWeight.SemiBold, color = c.textPrimary)
                Spacer(Modifier.height(4.dp))
                Text("Система отзывов", fontSize = 15.sp, color = c.textSecondary)

                Spacer(Modifier.height(36.dp))
                Text("Выберите роль для продолжения", fontSize = 15.sp, color = c.textPrimary)
                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = onUserClick,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    elevation = ButtonDefaults.elevation(0.dp, 0.dp),
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = c.accent,
                        contentColor = c.onAccent
                    )
                ) {
                    Text("Я клиент", fontSize = 16.sp)
                }

                Spacer(Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onAdminClick,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, c.border),
                    colors = ButtonDefaults.outlinedButtonColors(
                        backgroundColor = c.card,
                        contentColor = c.textPrimary
                    )
                ) {
                    Text("Я администратор", fontSize = 16.sp)
                }
            }
        }
    }
}
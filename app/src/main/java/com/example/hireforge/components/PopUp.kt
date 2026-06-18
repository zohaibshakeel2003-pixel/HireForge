package com.example.hireforge.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun HireForgePopup(
    message: String,
    isSuccess: Boolean, // Naya parameter: true for Green, false for Red
    onDismiss: () -> Unit
) {
    // Color decide karna based on success or error
    val themeColor = if (isSuccess) Color(0xFF4CAF50) else Color(0xFFF44336)

    AlertDialog(
        onDismissRequest = { onDismiss() },
        title = {
            Text(
                text = if (isSuccess) "Success!" else "Error",
                color = if (isSuccess) Color(0xFF4CAF50) else Color.Red,
                fontWeight = FontWeight.Bold
            )
        },
        text = { Text(text = message) },
        confirmButton = {
            Button(
                onClick = { onDismiss() },
                colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("OK", color = Color.White)
            }
        },
        shape = RoundedCornerShape(16.dp),
        containerColor = Color.White
    )
}
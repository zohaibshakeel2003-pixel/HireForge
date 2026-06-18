package com.example.hireforge.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.hireforge.utils.ChatSummary
import com.example.hireforge.utils.MainViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.type.Date
import java.text.SimpleDateFormat
import kotlin.text.format
import java.util.*
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatListScreen(viewModel: MainViewModel, navController: NavController) {
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    // ViewModel se chats ki list lene ke liye (Iska function neechay hai)
    val chatList by viewModel.getUserChatList(currentUserId).collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Messages", fontWeight = FontWeight.Bold) })
        }
    ) { padding ->
        if (chatList.isEmpty()) {
            Box(Modifier
                .fillMaxSize()
                .padding(padding), contentAlignment = Alignment.Center) {
                Text("No conversations yet", color = Color.Gray)
            }
        } else {
            LazyColumn(modifier = Modifier
                .fillMaxSize()
                .padding(padding)) {
                items(chatList) { chat ->
                    ChatItem(chat = chat) {
                        // Jab click ho to Detail Screen par jaye
                        navController.navigate("chat_detail/${chat.chatId}/${chat.otherUserId}/${chat.otherUserName}")
                    }
                }
            }
        }
    }
}

@Composable
fun ChatItem(chat: ChatSummary, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Profile Initial Circle
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(Color(0xFF2C8E88).copy(0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    chat.otherUserName.take(1).uppercase(),
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2C8E88)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(chat.otherUserName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(chat.lastMessage, color = Color.Gray, maxLines = 1, fontSize = 14.sp)
            }

            Text(
                text = formatTimestamp(chat.timestamp),
                fontSize = 12.sp,
                color = Color.LightGray
            )
        }
        Divider(
            modifier = Modifier.padding(horizontal = 16.dp),
            thickness = 0.5.dp,
            color = Color.LightGray
        )
    }
}



fun formatTimestamp(timestamp: Long): String {
    if (timestamp == 0L) return ""

    val date = Date(timestamp)
    val now = Calendar.getInstance()
    val messageDate = Calendar.getInstance().apply { time = date }

    return if (now.get(Calendar.DATE) == messageDate.get(Calendar.DATE)) {
        // Agar aaj ka message hai to sirf time dikhayein
        SimpleDateFormat("hh:mm a", Locale.getDefault()).format(date)
    } else {
        // Agar purana hai to date dikhayein
        SimpleDateFormat("MMM dd", Locale.getDefault()).format(date)
    }
}


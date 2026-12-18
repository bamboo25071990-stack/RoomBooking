package com.example.roombooking

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class Booking(val room: String, val timeSlot: String, val bookedBy: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    RoomBookingScreen()
                }
            }
        }
    }
}

@Composable
fun RoomBookingScreen() {
    val rooms = listOf("ห้องประชุม A", "ห้องคอมพิวเตอร์", "ห้องติวหนังสือ")
    val timeSlots = listOf("09:00 - 10:00", "10:00 - 11:00", "13:00 - 14:00", "14:00 - 15:00")

    var selectedRoom by remember { mutableStateOf(rooms.first()) }
    var selectedTime by remember { mutableStateOf(timeSlots.first()) }
    var userName by remember { mutableStateOf("") }
    var bookings by remember { mutableStateOf(listOf<Booking>()) }
    var message by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp).fillMaxSize()) {
        Text("RoomBooking", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = userName,
            onValueChange = { userName = it },
            label = { Text("ชื่อผู้จอง") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        Text("เลือกห้อง:", style = MaterialTheme.typography.titleMedium)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            rooms.forEach { room ->
                FilterChip(
                    selected = selectedRoom == room,
                    onClick = { selectedRoom = room },
                    label = { Text(room) }
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        Text("เลือกเวลา:", style = MaterialTheme.typography.titleMedium)
        Column {
            timeSlots.chunked(2).forEach { rowSlots ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowSlots.forEach { slot ->
                        FilterChip(
                            selected = selectedTime == slot,
                            onClick = { selectedTime = slot },
                            label = { Text(slot) }
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                val isDuplicate = bookings.any { it.room == selectedRoom && it.timeSlot == selectedTime }
                if (userName.isBlank()) {
                    message = "กรุณากรอกชื่อผู้จอง"
                } else if (isDuplicate) {
                    message = "ช่วงเวลานี้ถูกจองแล้ว!"
                } else {
                    bookings = bookings + Booking(selectedRoom, selectedTime, userName.trim())
                    message = "จอง $selectedRoom ($selectedTime) สำเร็จ"
                    userName = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("ยืนยันการจอง")
        }

        if (message.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(message, color = MaterialTheme.colorScheme.primary)
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("รายการจองทั้งหมด (${bookings.size})", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(bookings) { booking ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(booking.room, style = MaterialTheme.typography.titleSmall)
                            Text("${booking.timeSlot} • ${booking.bookedBy}")
                        }
                        TextButton(onClick = { bookings = bookings - booking }) {
                            Text("ยกเลิก")
                        }
                    }
                }
            }
        }
    }
}

package com.example.callguard

import android.app.role.RoleManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val Purple = Color(0xFF6546A5)
private val Pale = Color(0xFFF7F4FC)
private val Ink = Color(0xFF211A35)
private val Muted = Color(0xFF777184)

class MainActivity : ComponentActivity() {
    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NumberStore.init(applicationContext)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Purple, background = Pale, surface = Color.White, onSurface = Ink)) {
                CallGuardScreen(
                    onEnableCallerId = { requestScreeningRole() },
                    onNotificationPermission = {
                        if (Build.VERSION.SDK_INT >= 33) notificationPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                    }
                )
            }
        }
    }
    private fun requestScreeningRole() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val rm = getSystemService(RoleManager::class.java)
            if (rm.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) && !rm.isRoleHeld(RoleManager.ROLE_CALL_SCREENING))
                startActivity(rm.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING))
        }
    }
}

@Composable
private fun CallGuardScreen(onEnableCallerId: () -> Unit, onNotificationPermission: () -> Unit) {
    var number by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var spam by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var refresh by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf<String?>(null) }
    val entries = remember(refresh) { NumberStore.all() }
    val filtered = remember(entries, search) {
        val q = search.filter { it.isDigit() }
        if (search.isBlank()) entries else entries.filter {
            it.label.contains(search, ignoreCase = true) || (q.isNotBlank() && it.number.contains(q))
        }
    }
    Surface(Modifier.fillMaxSize(), color = Pale) {
        Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(Modifier.size(46.dp), shape = CircleShape, color = Purple) {
                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Shield, null, tint = Color.White) }
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("CALLGUARD", color = Purple, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.headlineMedium)
                    Text("BANGLADESH  •  CALLER ID", color = Muted, style = MaterialTheme.typography.labelSmall)
                }
            }
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Purple)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("Call protection", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                    Text("Identify numbers saved in your private database and screen your saved spam list.", color = Color.White.copy(alpha = .9f))
                    Button(onClick = onEnableCallerId, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Purple)) {
                        Text("Enable Android Caller ID", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = onNotificationPermission, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)) {
                        Text("Allow caller notifications")
                    }
                }
            }
            Text("NUMBER LOOKUP", color = Ink, fontWeight = FontWeight.Bold)
            OutlinedTextField(search, { search = it }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                placeholder = { Text("Search saved name or phone number") }, shape = RoundedCornerShape(13.dp))
            Text("ADD TO PRIVATE DATABASE", color = Ink, fontWeight = FontWeight.Bold)
            OutlinedTextField(number, { number = it }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                label = { Text("Bangladesh phone number") }, placeholder = { Text("01XXXXXXXXX") }, shape = RoundedCornerShape(13.dp))
            if (number.isNotBlank()) Text("Original allocation: ${BangladeshOperator.lookup(number)}", color = Muted, style = MaterialTheme.typography.bodySmall)
            OutlinedTextField(name, { name = it }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                label = { Text("Name / label") }, shape = RoundedCornerShape(13.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = spam, onCheckedChange = { spam = it })
                Text("Mark as spam")
            }
            Button(onClick = {
                val normalized = NumberStore.canonical(number)
                when {
                    normalized == null -> message = "Enter a valid Bangladesh mobile number: 01XXXXXXXXX or +8801XXXXXXXXX."
                    name.isBlank() && !spam -> message = "Enter a name or label for this number."
                    else -> {
                        NumberStore.put(normalized, name.ifBlank { "Reported spam" }, spam)
                        number = ""; name = ""; spam = false; refresh++
                        message = "Number saved successfully."
                    }
                }
            }, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(15.dp)) { Text("Save number", fontWeight = FontWeight.Bold) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("SAVED NUMBERS", color = Ink, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text("${entries.size} total", color = Muted, style = MaterialTheme.typography.bodySmall)
            }
            if (filtered.isEmpty()) {
                Text(if (entries.isEmpty()) "No numbers saved yet." else "No saved number matches your search.", color = Muted)
            } else {
                LazyColumn(modifier = Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    items(filtered, key = { it.number }) { entry ->
                        Card(shape = RoundedCornerShape(15.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(entry.label, fontWeight = FontWeight.SemiBold, color = Ink)
                                    Text(entry.number, color = Muted)
                                    Text(BangladeshOperator.lookup(entry.number), color = Muted, style = MaterialTheme.typography.bodySmall)
                                    Text(if (entry.spam) "SPAM • BLOCK LIST" else "SAVED CONTACT", color = if (entry.spam) MaterialTheme.colorScheme.error else Purple, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                                IconButton(onClick = { NumberStore.delete(entry.number); refresh++; message = "Number deleted." }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete number", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
            Text("Names come only from numbers you save. Prefix lookup shows original allocation, not a subscriber's identity. Number portability can change the current operator.", color = Muted, style = MaterialTheme.typography.labelSmall)
        }
    }
    if (message != null) AlertDialog(onDismissRequest = { message = null }, confirmButton = {
        TextButton(onClick = { message = null }) { Text("OK") }
    }, text = { Text(message!!) })
}

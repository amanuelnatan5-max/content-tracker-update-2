package com.projectcypher.contenttracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

private val Bg = Color(0xFF0B0D12)
private val Panel = Color(0xFF151923)
private val Accent = Color(0xFF9B8CFF)
private val Muted = Color(0xFF9299AA)

data class Idea(val id: Long, val title: String, val note: String, val status: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("content_tracker", MODE_PRIVATE)
        setContent {
            var ideas by remember {
                mutableStateOf(loadIdeas(prefs.getString("ideas", "[]") ?: "[]"))
            }
            fun save(updated: List<Idea>) {
                ideas = updated
                prefs.edit().putString("ideas", JSONArray().apply {
                    updated.forEach { idea ->
                        put(JSONObject().apply {
                            put("id", idea.id); put("title", idea.title)
                            put("note", idea.note); put("status", idea.status)
                        })
                    }
                }.toString()).apply()
            }
            TrackerScreen(
                ideas = ideas,
                onAdd = { title, note -> save(listOf(Idea(System.currentTimeMillis(), title, note, "Idea")) + ideas) },
                onStatus = { item, status -> save(ideas.map { if (it.id == item.id) it.copy(status = status) else it }) },
                onDelete = { item -> save(ideas.filterNot { it.id == item.id }) }
            )
        }
    }
}

private fun loadIdeas(raw: String): List<Idea> = try {
    val array = JSONArray(raw)
    (0 until array.length()).map { i ->
        val o = array.getJSONObject(i)
        Idea(o.getLong("id"), o.getString("title"), o.optString("note"), o.optString("status", "Idea"))
    }
} catch (_: Exception) { emptyList() }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackerScreen(
    ideas: List<Idea>,
    onAdd: (String, String) -> Unit,
    onStatus: (Idea, String) -> Unit,
    onDelete: (Idea) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }
    var filter by remember { mutableStateOf("All") }
    val statuses = listOf("Idea", "Planning", "In Progress", "Published")
    val published = ideas.count { it.status == "Published" }
    val progress = if (ideas.isEmpty()) 0f else published.toFloat() / ideas.size
    val animatedProgress by animateFloatAsState(progress, label = "progress")

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Accent,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(containerColor = Bg, floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }, containerColor = Accent, contentColor = Bg) {
                Icon(Icons.Default.Add, contentDescription = "Add idea")
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(24.dp))
                Text("CYPHER STUDIO", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                Spacer(Modifier.height(8.dp))
                Text("Content tracker", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Text("Turn ideas into published work.", color = Muted, fontSize = 14.sp)
                Spacer(Modifier.height(22.dp))
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("YOUR MOMENTUM", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                                Text("$published / ${ideas.size} published", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                            }
                            Box(Modifier.size(48.dp).clip(CircleShape).background(Accent.copy(alpha = .15f)), contentAlignment = Alignment.Center) {
                                Text("${(animatedProgress * 100).toInt()}%", color = Accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        LinearProgressIndicator(progress = { animatedProgress }, modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape), color = Accent, trackColor = Color(0xFF292E3B))
                    }
                }
                Spacer(Modifier.height(22.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Your pipeline", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("${ideas.size} items", color = Muted, fontSize = 12.sp)
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf("All") .plus(statuses).forEach { value ->
                        FilterChip(selected = filter == value, onClick = { filter = value }, label = { Text(value, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Accent, selectedLabelColor = Bg))
                    }
                }
                Spacer(Modifier.height(8.dp))
                val visible = ideas.filter { filter == "All" || it.status == filter }
                if (visible.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Nothing here yet", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                            Text("Tap + to capture your next idea.", color = Muted, fontSize = 13.sp)
                        }
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 90.dp)) {
                        items(visible, key = { it.id }) { idea ->
                            IdeaCard(idea, statuses, { onStatus(idea, it) }, { onDelete(idea) })
                        }
                    }
                }
            }
        }
        if (showAdd) AddIdeaDialog(
            onDismiss = { showAdd = false },
            onSave = { title, note -> onAdd(title, note); showAdd = false }
        )
    }
}

@Composable
private fun IdeaCard(idea: Idea, statuses: List<String>, onStatus: (String) -> Unit, onDelete: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(idea.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    if (idea.note.isNotBlank()) Text(idea.note, color = Muted, fontSize = 12.sp)
                }
                IconButton(onClick = onDelete) { Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = Muted) }
            }
            Spacer(Modifier.height(9.dp))
            var expanded by remember { mutableStateOf(false) }
            Box {
                AssistChip(onClick = { expanded = true }, label = { Text(idea.status, fontSize = 11.sp) },
                    colors = AssistChipDefaults.assistChipColors(labelColor = Accent, containerColor = Accent.copy(alpha = .12f)))
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    statuses.forEach { status ->
                        DropdownMenuItem(text = { Text(status) }, onClick = { onStatus(status); expanded = false })
                    }
                }
            }
        }
    }
}

@Composable
private fun AddIdeaDialog(onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Capture an idea") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Video / content title") }, singleLine = true)
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Notes (optional)") })
            }
        },
        confirmButton = { TextButton(onClick = { if (title.isNotBlank()) onSave(title.trim(), note.trim()) }, enabled = title.isNotBlank()) { Text("Add idea") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        containerColor = Panel, titleContentColor = Color.White, textContentColor = Muted
    )
}

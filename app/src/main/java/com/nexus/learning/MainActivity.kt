package com.nexus.learning

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Space = Color(0xFF080F1D)
private val Panel = Color(0xFF111E30)
private val Ice = Color(0xFF8CCFFF)
private val Ink = Color(0xFFE1EDF9)
private val Muted = Color(0xFF91A7BE)
private val Mint = Color(0xFF7DDDB0)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { NexusHome() } }
    }
}

@Composable
private fun NexusHome() {
    Surface(Modifier.fillMaxSize(), color = Space) {
        Column(
            Modifier.fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF10233B), Space, Space)))
                .padding(horizontal = 22.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("N E X U S", color = Ice, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("Your learning universe", color = Muted, fontSize = 12.sp)
                }
                Text("✦", color = Ice, fontSize = 26.sp)
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("TODAY", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Text("Make today count.", color = Ink, fontSize = 29.sp, fontWeight = FontWeight.Bold)
                Text("A clear plan. One task at a time.", color = Muted, fontSize = 14.sp)
            }
            Card(colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("DAILY OVERVIEW", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("0 / 0 completed", color = Ice, fontSize = 12.sp)
                    }
                    Text("Your schedule is ready to be built.", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text("Weekly plans, tasks and review sessions will live here.", color = Muted, fontSize = 13.sp)
                    Box(Modifier.fillMaxWidth().height(5.dp).background(Color(0xFF26384D), RoundedCornerShape(50)))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryCard("VOCABULARY", "0 due", Modifier.weight(1f))
                SummaryCard("MISTAKES", "0 to review", Modifier.weight(1f))
            }
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF14283A)),
                shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("✧", color = Mint, fontSize = 25.sp)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("A gentle nudge", color = Ink, fontWeight = FontWeight.SemiBold)
                        Text("Your reminders will help you return to what matters.", color = Muted, fontSize = 12.sp)
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            Button(onClick = { }, modifier = Modifier.fillMaxWidth().height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Ice, contentColor = Space),
                shape = RoundedCornerShape(16.dp)) {
                Text("Begin building my study day", fontWeight = FontWeight.Bold)
            }
            Text("PLAN  •  REVIEW  •  REMEMBER  •  GROW",
                Modifier.fillMaxWidth(), color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun SummaryCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(value, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

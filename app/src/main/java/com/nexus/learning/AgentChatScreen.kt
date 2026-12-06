package com.nexus.learning

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexus.learning.ai.ProviderPreset
import com.nexus.learning.data.local.ChatMessageEntity
import kotlinx.coroutines.launch

private val ChatBackground = Color(0xFF080F1D)
private val ChatPanel = Color(0xFF111E30)
private val ChatPanelAlt = Color(0xFF172A40)
private val ChatIce = Color(0xFF8CCFFF)
private val ChatInk = Color(0xFFE1EDF9)
private val ChatMuted = Color(0xFF91A7BE)

@Composable
internal fun AgentChatScreen(
    messages: List<ChatMessageEntity>,
    userName: String,
    agentName: String,
    userAvatarPath: String,
    agentAvatarPath: String,
    userAvatarEmoji: String,
    agentAvatarEmoji: String,
    providers: List<ProviderPreset>,
    selectedProviderId: String,
    onSelectProvider: (String) -> Unit,
    onSend: suspend (String, String) -> Unit,
    onOpenProviderSettings: () -> Unit,
    onSaveProfile: (String, String, String, String) -> Unit,
    onPickUserAvatar: () -> Unit,
    onPickAgentAvatar: () -> Unit,
    onClearChat: () -> Unit
) {
    var draft by rememberSaveable { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var showProfileDialog by rememberSaveable { mutableStateOf(false) }
    var editUserName by remember(showProfileDialog, userName) { mutableStateOf(userName) }
    var editAgentName by remember(showProfileDialog, agentName) { mutableStateOf(agentName) }
    var editUserEmoji by remember(showProfileDialog, userAvatarEmoji) { mutableStateOf(userAvatarEmoji) }
    var editAgentEmoji by remember(showProfileDialog, agentAvatarEmoji) { mutableStateOf(agentAvatarEmoji) }
    val scope = rememberCoroutineScope()
    val selectedProvider = providers.firstOrNull { it.id == selectedProviderId } ?: providers.firstOrNull()
    val submitMessage: () -> Unit = {
        val text = draft.trim()
        val providerId = selectedProvider?.id
        if (text.isNotEmpty() && !sending && providerId != null) {
            draft = ""
            scope.launch {
                sending = true
                try { onSend(text, providerId) } finally { sending = false }
            }
        }
    }

    Column(
        Modifier.fillMaxSize().background(ChatBackground).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("NEXUS · 对话", color = ChatIce, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(agentName, color = ChatInk, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text(selectedProvider?.displayName ?: "尚未连接模型", color = ChatMuted, fontSize = 10.sp)
            }
            AvatarView(agentAvatarPath, agentAvatarEmoji, 44)
            IconButton(onClick = { showProfileDialog = true }) {
                Icon(Icons.Default.Settings, contentDescription = "个性化设置", tint = ChatIce)
            }
        }

        if (providers.isNotEmpty()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                providers.forEach { provider ->
                    FilterChip(
                        selected = selectedProvider?.id == provider.id,
                        onClick = { onSelectProvider(provider.id) },
                        label = { Text(provider.displayName, fontSize = 10.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF1B3852),
                            selectedLabelColor = ChatIce,
                            labelColor = ChatMuted
                        )
                    )
                }
            }
        } else {
            Card(colors = CardDefaults.cardColors(containerColor = ChatPanel), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("还没有连接模型", color = ChatInk, fontWeight = FontWeight.SemiBold)
                    Text("先在 AI 设置中保存你自己的服务商 API Key。密钥只保存在本机加密存储中。", color = ChatMuted, fontSize = 11.sp)
                    TextButton(onClick = onOpenProviderSettings) { Text("打开 AI 设置", color = ChatIce) }
                }
            }
        }

        Card(
            Modifier.weight(1f).fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ChatPanel),
            shape = RoundedCornerShape(20.dp)
        ) {
            if (messages.isEmpty()) {
                Column(
                    Modifier.fillMaxSize().padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    AvatarView(agentAvatarPath, agentAvatarEmoji, 64)
                    Spacer(Modifier.height(12.dp))
                    Text("从一个问题开始。", color = ChatInk, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("可以让我拆解英语背诵材料、解释错题，或一起调整今天的计划。", color = ChatMuted, fontSize = 12.sp, lineHeight = 18.sp)
                }
            } else {
                LazyColumn(
                    Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(messages, key = { it.id }) { message ->
                        val isUser = message.role == "user"
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
                            verticalAlignment = Alignment.Top
                        ) {
                            if (!isUser) {
                                AvatarView(agentAvatarPath, agentAvatarEmoji, 30)
                                Spacer(Modifier.width(7.dp))
                            }
                            Column(
                                Modifier.widthIn(max = 290.dp),
                                horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
                            ) {
                                Text(if (isUser) userName else agentName, color = ChatMuted, fontSize = 9.sp)
                                Surface(
                                    color = if (isUser) Color(0xFF173653) else ChatPanelAlt,
                                    shape = RoundedCornerShape(
                                        topStart = 15.dp, topEnd = 15.dp,
                                        bottomStart = if (isUser) 15.dp else 4.dp,
                                        bottomEnd = if (isUser) 4.dp else 15.dp
                                    )
                                ) {
                                    Text(
                                        message.content,
                                        Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        color = ChatInk,
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp
                                    )
                                }
                            }
                            if (isUser) {
                                Spacer(Modifier.width(7.dp))
                                AvatarView(userAvatarPath, userAvatarEmoji, 30)
                            }
                        }
                    }
                    if (sending) {
                        item {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AvatarView(agentAvatarPath, agentAvatarEmoji, 30)
                                Spacer(Modifier.width(8.dp))
                                Text("正在思考…", color = ChatMuted, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        Text(
            "消息会发送给当前选择的模型服务商。请勿输入密码、证件号等敏感信息。",
            color = ChatMuted,
            fontSize = 9.sp
        )
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("输入消息…", color = ChatMuted) },
                shape = RoundedCornerShape(18.dp),
                minLines = 1,
                maxLines = 4,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    val text = draft.trim()
                    if (text.isNotEmpty() && !isSending && selectedProvider != null) {
                        draft = ""
                        scope.launch { onSend(text, selectedProvider.id) }
                    }
                }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = ChatInk,
                    unfocusedTextColor = ChatInk,
                    focusedBorderColor = ChatIce,
                    unfocusedBorderColor = Color(0xFF31465E),
                    cursorColor = ChatIce
                )
            )
            IconButton(
                onClick = {
                    val text = draft.trim()
                    if (text.isNotEmpty() && !isSending && selectedProvider != null) {
                        draft = ""
                        scope.launch { onSend(text) }
                    }
                },
                enabled = draft.isNotBlank() && !isSending && selectedProvider != null,
                modifier = Modifier.size(48.dp).clip(CircleShape).background(if (draft.isNotBlank() && !isSending && selectedProvider != null) ChatIce else ChatPanelAlt)
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "发送", tint = ChatBackground)
            }
        }
    }

    if (showProfileDialog) {
        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            containerColor = ChatPanel,
            title = { Text("个性化对话", color = ChatInk) },
            text = {
                Column(Modifier.heightIn(max = 500.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("你的昵称与头像", color = ChatIce, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    OutlinedTextField(editUserName, { editUserName = it }, label = { Text("你的昵称") }, singleLine = true)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AvatarView(userAvatarPath, editUserEmoji, 36)
                        TextButton(onClick = onPickUserAvatar) { Text("选择我的头像", color = ChatIce) }
                    }
                    EmojiPicker(editUserEmoji, { editUserEmoji = it })
                    Divider(color = Color(0xFF293B50))
                    Text("Agent 的名字与头像", color = ChatIce, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    OutlinedTextField(editAgentName, { editAgentName = it }, label = { Text("Agent 名称") }, singleLine = true)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AvatarView(agentAvatarPath, editAgentEmoji, 36)
                        TextButton(onClick = onPickAgentAvatar) { Text("选择 Agent 头像", color = ChatIce) }
                    }
                    EmojiPicker(editAgentEmoji, { editAgentEmoji = it })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onSaveProfile(editUserName, editAgentName, editUserEmoji, editAgentEmoji)
                    showProfileDialog = false
                }) { Text("保存", color = ChatIce) }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = onClearChat) { Text("清空对话", color = Color(0xFFFF9BA8)) }
                    TextButton(onClick = { showProfileDialog = false }) { Text("取消", color = ChatMuted) }
                }
            }
        )
    }
}

@Composable
private fun EmojiPicker(selected: String, onSelect: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("🌙", "✨", "🐈", "🪐", "🛰️", "🦊").forEach { emoji ->
            Surface(
                onClick = { onSelect(emoji) },
                color = if (selected == emoji) Color(0xFF1B3852) else ChatPanelAlt,
                shape = CircleShape
            ) {
                Text(emoji, Modifier.padding(7.dp), fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun AvatarView(path: String, emoji: String, size: Int) {
    val bitmap = remember(path) {
        if (path.isBlank()) null else runCatching {
            BitmapFactory.decodeFile(path)?.asImageBitmap()
        }.getOrNull()
    }
    Box(
        Modifier.size(size.dp).clip(CircleShape).background(ChatPanelAlt),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(bitmap, contentDescription = "头像", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            Text(emoji, fontSize = (size * 0.48f).sp)
        }
    }
}

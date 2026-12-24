package com.example.securesettingsnavi

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                AppRoot()
            }
        }
    }
}

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val dark = isSystemInDarkTheme()
    // minSdk 33 なので、壁紙の色に合わせる Material You の配色が常に使えます
    val scheme = if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    MaterialTheme(colorScheme = scheme, content = content)
}

/** 画面の切り替え（一覧 ⇔ アプリ選択）だけを持つ、いちばん外側 */
@Composable
fun AppRoot() {
    var showAppPicker by rememberSaveable { mutableStateOf(false) }
    if (showAppPicker) {
        BackHandler { showAppPicker = false }
        AppPickerScreen(onBack = { showAppPicker = false })
    } else {
        ShortcutListScreen(onOpenAppPicker = { showAppPicker = true })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShortcutListScreen(onOpenAppPicker: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }

    val filtered = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) SHORTCUTS else SHORTCUTS.filter {
            it.title.lowercase().contains(q) ||
                it.summary.lowercase().contains(q) ||
                (it.onScreenLabel?.lowercase()?.contains(q) ?: false)
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("安全設定ナビ") }) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Text(
                    "よく使う安全設定へ、すぐに移動できます。タップすると説明と手順が出ます。",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    placeholder = { Text("さがす（例：PIN、USB、VPN）") },
                )
            }
            Category.entries.forEach { category ->
                val inCategory = filtered.filter { it.category == category }
                if (inCategory.isNotEmpty()) {
                    item(key = "header_${category.name}") {
                        Text(
                            category.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 12.dp, bottom = 2.dp),
                        )
                    }
                    items(inCategory, key = { it.id }) { shortcut ->
                        ShortcutCard(shortcut) {
                            if (shortcut.opensAppPicker) onOpenAppPicker() else selectedId = shortcut.id
                        }
                    }
                }
            }
            if (filtered.isEmpty()) {
                item { Text("見つかりませんでした。別の言葉で探してみてください。") }
            }
            item {
                Text(
                    "このアプリはインターネットに接続せず、情報も集めません。設定を変えるのは、いつもあなた自身の操作です。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 16.dp),
                )
            }
        }
    }

    val selected = SHORTCUTS.firstOrNull { it.id == selectedId }
    if (selected != null) {
        ShortcutDialog(selected, onDismiss = { selectedId = null })
    }
}

@Composable
fun ShortcutCard(shortcut: Shortcut, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(Modifier.padding(14.dp)) {
            Text(shortcut.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            if (shortcut.onScreenLabel != null) {
                Text(
                    "画面の表示：${shortcut.onScreenLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(shortcut.summary, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                AssistChip(onClick = onClick, label = { Text(shortcut.reach.label) })
                if (shortcut.warning != null) {
                    Spacer(Modifier.padding(4.dp))
                    Icon(
                        Icons.Filled.Warning,
                        contentDescription = "注意あり",
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

@Composable
fun ShortcutDialog(shortcut: Shortcut, onDismiss: () -> Unit) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(shortcut.title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(shortcut.summary)
                Spacer(Modifier.height(10.dp))
                Text("なぜ大事？", fontWeight = FontWeight.Bold)
                Text(shortcut.why)
                if (shortcut.warning != null) {
                    Spacer(Modifier.height(10.dp))
                    Text("ご注意", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                    Text(shortcut.warning, color = MaterialTheme.colorScheme.error)
                }
                if (shortcut.steps.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text("開いた後の手順", fontWeight = FontWeight.Bold)
                    shortcut.steps.forEachIndexed { i, step ->
                        Text("${i + 1}. $step", modifier = Modifier.padding(top = 2.dp))
                    }
                }
                if (shortcut.altRoute != null) {
                    Spacer(Modifier.height(10.dp))
                    Text("うまく見つからない時", fontWeight = FontWeight.Bold)
                    Text(shortcut.altRoute.note)
                    TextButton(onClick = {
                        report(context, Launcher.open(context, shortcut.altRoute.targets))
                    }) { Text(shortcut.altRoute.buttonLabel) }
                }
                if (shortcut.unverified != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "メモ：${shortcut.unverified}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { report(context, Launcher.open(context, shortcut.targets)) }) {
                Text("設定をひらく")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("とじる") }
        },
    )
}

/** 開けなかった時だけ、短いお知らせを出す */
fun report(context: Context, result: OpenResult) {
    val message = when (result) {
        OpenResult.OPENED -> return
        OpenResult.FELL_BACK_TO_SETTINGS ->
            "この画面は直接開けなかったので、設定のトップを開きました。手順を参考に進んでください。"
        OpenResult.FAILED -> "設定アプリを開けませんでした。"
    }
    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
}

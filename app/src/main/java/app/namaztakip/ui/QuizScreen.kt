package app.namaztakip.ui

import android.content.Context
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.namaztakip.content.Question
import app.namaztakip.content.QuizBank
import app.namaztakip.content.QuizCategory

private const val ROUND = 10

private class RoundQ(val q: Question, val options: List<String>, val correct: Int)

private fun newRound(category: QuizCategory?, fresh: Boolean = false): List<RoundQ> =
    (if (fresh) QuizBank.fresh else QuizBank.of(category)).shuffled().take(ROUND).map { q ->
        val opts = q.options.shuffled()
        RoundQ(q, opts, opts.indexOf(q.options[q.answer]))
    }

private fun bestKey(c: QuizCategory?, fresh: Boolean = false) = if (fresh) "best_FRESH" else "best_${c?.name ?: "MIX"}"

@Composable
fun QuizScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("quiz", Context.MODE_PRIVATE) }
    var category by remember { mutableStateOf<QuizCategory?>(null) }
    var round by remember { mutableStateOf<List<RoundQ>?>(null) }
    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var picked by remember { mutableStateOf<Int?>(null) }

    var fresh by remember { mutableStateOf(false) }
    fun start(c: QuizCategory?, f: Boolean = false) {
        category = c; fresh = f; round = newRound(c, f); index = 0; score = 0; picked = null
    }

    val r = round
    if (r == null) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(2) }) {
                Text(
                    "Bir kategori seç, $ROUND soruluk turda bilgini sına.",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }
            item(span = { GridItemSpan(2) }) {
                val best = prefs.getInt(bestKey(null, true), -1)
                GridTile("Yeni sorular", "${QuizBank.fresh.size} yeni soru eklendi", TilePalette.of(0), height = 120.dp,
                    badge = if (best >= 0) "En iyi $best/$ROUND" else "YENİ", highlighted = best < 0, top = { TileEmoji("✨") }) { start(null, true) }
            }
            item(span = { GridItemSpan(2) }) {
                val best = prefs.getInt(bestKey(null), -1)
                GridTile("Karışık", "${QuizBank.all.size} soru · tüm kategoriler", TilePalette.of(6), height = 120.dp,
                    badge = if (best >= 0) "En iyi $best/$ROUND" else null, top = { TileEmoji("📚") }) { start(null) }
            }
            items(QuizCategory.entries.size) { i ->
                val c = QuizCategory.entries[i]
                val best = prefs.getInt(bestKey(c), -1)
                GridTile(c.label, "${QuizBank.of(c).size} soru", TilePalette.of(i), badge = if (best >= 0) "$best/$ROUND" else null,
                    top = { TileEmoji(c.emoji) }) { start(c) }
            }
        }
        return
    }

    if (index >= r.size) {
        val best = prefs.getInt(bestKey(category, fresh), -1)
        val isRecord = score > best
        if (isRecord) prefs.edit().putInt(bestKey(category, fresh), score).apply()
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(if (score >= r.size * 0.8) "🏆" else if (score >= r.size / 2) "👏" else "📚", fontSize = 64.sp)
            Text("$score / ${r.size}", fontSize = 48.sp, fontWeight = FontWeight.Bold)
            Text(
                when {
                    isRecord -> "Yeni rekor!"
                    score >= r.size * 0.8 -> "Maşallah, çok iyi!"
                    score >= r.size / 2 -> "Güzel, biraz daha çalışalım."
                    else -> "Namaz Rehberi'ne göz atıp tekrar dene."
                },
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(24.dp))
            Button(onClick = { start(category, fresh) }, modifier = Modifier.fillMaxWidth()) { Text("Tekrar oyna") }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { round = null }, modifier = Modifier.fillMaxWidth()) { Text("Kategori seç") }
        }
        return
    }

    val cur = r[index]
    val progress by animateFloatAsState((index + 1f) / r.size, label = "quiz")
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("${cur.q.category.emoji} ${cur.q.category.label}", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
            Text("Soru ${index + 1}/${r.size} · Puan $score", style = MaterialTheme.typography.labelLarge)
        }
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth(), drawStopIndicator = {})
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        ) {
            Text(
                cur.q.text,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(24.dp),
            )
        }
        val cs = MaterialTheme.colorScheme
        cur.options.forEachIndexed { i, opt ->
            val p = picked
            val container = when {
                p == null -> cs.surfaceContainer
                i == cur.correct -> Color3.correct
                i == p -> cs.errorContainer
                else -> cs.surfaceContainer
            }
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = container),
                border = if (p == null) BorderStroke(1.dp, cs.outlineVariant) else null,
                modifier = Modifier.fillMaxWidth().clickable(enabled = p == null) {
                    picked = i
                    if (i == cur.correct) score++
                },
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("ABCD"[i].toString(), fontWeight = FontWeight.Bold, color = cs.primary)
                    Spacer(Modifier.width(14.dp))
                    Text(opt, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    if (p != null && i == cur.correct) Text("✓", fontWeight = FontWeight.Bold)
                    if (p == i && i != cur.correct) Text("✗", fontWeight = FontWeight.Bold)
                }
            }
        }
        if (picked != null) {
            Text(
                if (picked == cur.correct) "Doğru! 🎉" else "Yanlış. Doğru cevap: ${cur.options[cur.correct]}",
                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
            )
            if (cur.q.note.isNotBlank()) Text(cur.q.note, style = MaterialTheme.typography.bodyMedium)
            Button(onClick = { index++; picked = null }, modifier = Modifier.fillMaxWidth()) {
                Text(if (index + 1 < r.size) "Sonraki soru" else "Sonucu gör")
            }
        }
    }
}

private object Color3 {
    val correct = androidx.compose.ui.graphics.Color(0xFF9BE3B9)
}

@Composable
private fun CategoryRow(emoji: String, label: String, count: Int, best: Int, onClick: () -> Unit) {
    Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 28.sp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("$count soru", style = MaterialTheme.typography.bodySmall)
            }
            if (best >= 0) Text("En iyi: $best/$ROUND", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}

package app.namaztakip.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.namaztakip.content.Zekat
import java.text.NumberFormat
import java.util.Locale

private const val NISAP_GRAM = 80.18

/** Basit zekât hesaplayıcı: altın gram fiyatını kullanıcı girer (internet gerekmez). */
@Composable
fun ZekatScreen() {
    var showInfo by rememberSaveable { mutableStateOf(false) }
    if (showInfo) {
        androidx.activity.compose.BackHandler { showInfo = false }
        FikihScreen(Zekat.sections, "Kaynak: Diyanet İşleri Başkanlığı İlmihali. Kesin hesap için müftülüğe danışabilirsiniz.")
        return
    }
    var price by rememberSaveable { mutableStateOf("") }
    var gold by rememberSaveable { mutableStateOf("") }
    var cash by rememberSaveable { mutableStateOf("") }
    var trade by rememberSaveable { mutableStateOf("") }
    var receivable by rememberSaveable { mutableStateOf("") }
    var debt by rememberSaveable { mutableStateOf("") }
    fun n(s: String) = (if (s.contains(",")) s.replace(".", "").replace(",", ".") else s).toDoubleOrNull() ?: 0.0
    val p = n(price)
    val total = n(gold) * p + n(cash) + n(trade) + n(receivable) - n(debt)
    val nisap = NISAP_GRAM * p
    val due = if (p > 0 && total >= nisap) total * 0.025 else 0.0
    val fmt = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("tr-TR"))
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF2E7D4F), Color(0xFF123A24)))).padding(20.dp),
        ) {
            Text("Ödenecek zekât", color = Color(0xFFF2C45A), style = MaterialTheme.typography.labelLarge)
            Text(fmt.format(due), color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold)
            Text(
                when {
                    p <= 0 -> "Hesap için önce altının gram fiyatını gir."
                    total < nisap -> "Nisap: ${fmt.format(nisap)}. Varlığın nisaba ulaşmıyor, zekât düşmez."
                    else -> "Nisap: ${fmt.format(nisap)} · Net varlık: ${fmt.format(total)} · Oran %2,5"
                },
                color = Color.White.copy(alpha = 0.88f), style = MaterialTheme.typography.bodySmall,
            )
        }
        Field("Altının gram fiyatı (TL)", price) { price = it }
        Field("Altın (gram)", gold) { gold = it }
        Field("Nakit ve banka (TL)", cash) { cash = it }
        Field("Ticaret malı (TL)", trade) { trade = it }
        Field("Tahsili umulan alacak (TL)", receivable) { receivable = it }
        Field("Borçlar (TL)", debt) { debt = it }
        Text(
            "Nisap, temel ihtiyaçlar ve borçlar dışında 80,18 gram altın değerindeki varlıktır. Üzerinden bir kamerî yıl geçen varlığın kırkta biri zekât olarak verilir. Ev, araba, ev eşyası gibi kullanım eşyaları hesaba katılmaz.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedButton(onClick = { showInfo = true }, Modifier.fillMaxWidth()) { Text("📘 Zekât ve fitre hakkında bilgi") }
    }
}

@Composable
private fun Field(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value, { v -> onChange(v.filter { it.isDigit() || it == ',' || it == '.' }) },
        label = { Text(label) }, singleLine = true, modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = RoundedCornerShape(16.dp),
    )
}

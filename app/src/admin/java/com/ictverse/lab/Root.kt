package com.ictverse.lab
import android.content.Context
import android.util.Base64
import androidx.activity.compose.BackHandler
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import java.security.KeyFactory
import java.security.Signature
import java.security.spec.PKCS8EncodedKeySpec
import java.time.LocalDate

// shortcut: private key is baked into this APK (build-time ADMIN_PRIVATE_KEY), so share Admin only with trusted people.
private fun issue(id: String, days: Long): String {
    val expiry = LocalDate.now().toEpochDay() + days
    val key = KeyFactory.getInstance("EC")
        .generatePrivate(PKCS8EncodedKeySpec(Base64.decode(BuildConfig.ADMIN_PRIVATE_KEY, Base64.DEFAULT)))
    val sig = Signature.getInstance("SHA256withECDSA").run {
        initSign(key)
        update("$id|$expiry".toByteArray())
        sign()
    }
    return "$expiry.${Base64.encodeToString(sig, Base64.NO_WRAP)}"
}

@Composable
fun Root(store: Store) {
    val prefs = LocalContext.current.getSharedPreferences("admin", Context.MODE_PRIVATE)
    val clip = LocalClipboardManager.current
    var name by remember { mutableStateOf("") }
    var id by remember { mutableStateOf("") }
    var days by remember { mutableStateOf("365") }
    var code by remember { mutableStateOf("") }
    var list by remember { mutableStateOf(prefs.getString("list", "") ?: "") }
    var learn by remember { mutableStateOf(false) }
    BackHandler(learn) { learn = false }
    if (learn) App(store) else Page {
        Text("ICTVerse Admin", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(name, { name = it }, label = { Text("Student name") })
        OutlinedTextField(id, { id = it.trim(); code = "" }, label = { Text("Student's Device ID") })
        OutlinedTextField(days, { days = it.filter(Char::isDigit).take(4) }, label = { Text("Valid for (days)") })
        Wide("Approve and copy access code") {
            val d = days.toLongOrNull()
            if (name.isNotBlank() && id.isNotBlank() && d != null) {
                code = issue(id, d)
                clip.setText(AnnotatedString(code))
                list = "$name | $id | until ${LocalDate.now().plusDays(d)}\n$list"
                prefs.edit().putString("list", list).apply()
            } else code = "Fill in name, Device ID and days."
        }
        Text(code)
        Text("Approved\n$list")
        Wide("Open learning app") { learn = true }
    }
}

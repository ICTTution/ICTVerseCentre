package com.ictverse.lab
import android.content.Context
import android.provider.Settings
import android.util.Base64
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import java.security.KeyFactory
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import java.time.LocalDate

// Code format: expiryDay.signature, signed over "deviceId|expiryDay"
private fun valid(id: String, code: String) = runCatching {
    val (expiry, sig) = code.split(".")
    val key = KeyFactory.getInstance("EC")
        .generatePublic(X509EncodedKeySpec(Base64.decode(BuildConfig.ADMIN_KEY, Base64.DEFAULT)))
    Signature.getInstance("SHA256withECDSA").run {
        initVerify(key)
        update("$id|$expiry".toByteArray())
        verify(Base64.decode(sig, Base64.DEFAULT)) && LocalDate.now().toEpochDay() <= expiry.toLong()
    }
}.getOrDefault(false)

@Composable
fun Root(store: Store) {
    val context = LocalContext.current
    val id = remember { Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID) }
    val prefs = remember { context.getSharedPreferences("access", Context.MODE_PRIVATE) }
    var allowed by remember { mutableStateOf(valid(id, prefs.getString("code", "") ?: "")) }
    var input by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    val clip = LocalClipboardManager.current
    if (allowed) App(store) else Page {
        Text("ICTVerse", style = MaterialTheme.typography.headlineLarge)
        Text("Send your Device ID to the administrator, then paste the access code you receive.")
        Text("Device ID: $id")
        Wide("Copy Device ID") { clip.setText(AnnotatedString(id)) }
        OutlinedTextField(input, { input = it }, label = { Text("Access code") })
        Wide("Activate") {
            val code = input.filterNot { it.isWhitespace() }
            if (valid(id, code)) { prefs.edit().putString("code", code).apply(); allowed = true }
            else error = "Code is wrong, expired or for another phone. Ask the administrator for a new one."
        }
        Text(error)
    }
}

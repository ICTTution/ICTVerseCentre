package com.ictverse.lab
import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.activity.compose.BackHandler
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import java.security.*
import java.security.spec.ECGenParameterSpec
import java.time.LocalDate

// The private key is created on this phone and never leaves the Android Keystore.
private fun keys(): KeyStore {
    val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
    if (!ks.containsAlias("admin")) KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_EC, "AndroidKeyStore").run {
        initialize(KeyGenParameterSpec.Builder("admin", KeyProperties.PURPOSE_SIGN)
            .setDigests(KeyProperties.DIGEST_SHA256)
            .setAlgorithmParameterSpec(ECGenParameterSpec("secp256r1")).build())
        generateKeyPair()
    }
    return ks
}

private fun b64(b: ByteArray) = Base64.encodeToString(b, Base64.NO_WRAP)

private fun issue(id: String, days: Long): String {
    val expiry = LocalDate.now().toEpochDay() + days
    val sig = Signature.getInstance("SHA256withECDSA").run {
        initSign(keys().getKey("admin", null) as PrivateKey)
        update("$id|$expiry".toByteArray())
        sign()
    }
    return "$expiry.${b64(sig)}"
}

@Composable
fun Root(store: Store) {
    val prefs = LocalContext.current.getSharedPreferences("admin", Context.MODE_PRIVATE)
    val clip = LocalClipboardManager.current
    val publicKey = remember { b64(keys().getCertificate("admin").publicKey.encoded) }
    var name by remember { mutableStateOf("") }
    var id by remember { mutableStateOf("") }
    var days by remember { mutableStateOf("365") }
    var code by remember { mutableStateOf("") }
    var list by remember { mutableStateOf(prefs.getString("list", "") ?: "") }
    var learn by remember { mutableStateOf(false) }
    BackHandler(learn) { learn = false }
    if (learn) App(store) else Page {
        Text("ICTVerse Admin", style = MaterialTheme.typography.headlineMedium)
        Wide("Copy public key (needed once to build the student app)") { clip.setText(AnnotatedString(publicKey)) }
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

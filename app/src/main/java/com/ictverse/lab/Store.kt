package com.ictverse.lab
import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.ds by preferencesDataStore("progress")
data class Progress(val lessons: Set<String> = emptySet(), val solved: Set<String> = emptySet(),
    val scores: String = "", val streak: Int = 0, val last: Int = 0)

class Store(private val c: Context) {
    private val L = stringSetPreferencesKey("lessons")
    private val S = stringSetPreferencesKey("solved")
    private val Q = stringPreferencesKey("scores")
    private val N = intPreferencesKey("streak")
    private val D = longPreferencesKey("day")
    private val V = intPreferencesKey("last")
    val progress = c.ds.data.map {
        val alive = LocalDate.now().toEpochDay() - (it[D] ?: 0) <= 1
        Progress(it[L] ?: emptySet(), it[S] ?: emptySet(), it[Q] ?: "", if (alive) it[N] ?: 0 else 0, it[V] ?: 0)
    }
    private fun streak(p: MutablePreferences) {
        val today = LocalDate.now().toEpochDay()
        val day = p[D] ?: 0
        if (day != today) { p[N] = if (day == today - 1) (p[N] ?: 0) + 1 else 1; p[D] = today }
    }
    suspend fun visit(i: Int) { c.ds.edit { it[V] = i } }
    suspend fun lesson(i: Int) { c.ds.edit { it[L] = (it[L] ?: emptySet()) + "$i"; streak(it) } }
    suspend fun solve(i: Int) { c.ds.edit { it[S] = (it[S] ?: emptySet()) + "$i"; streak(it) } }
    suspend fun score(s: String) {
        c.ds.edit { it[Q] = (listOf(s) + (it[Q] ?: "").lines()).filter(String::isNotBlank).take(10).joinToString("\n"); streak(it) }
    }
}

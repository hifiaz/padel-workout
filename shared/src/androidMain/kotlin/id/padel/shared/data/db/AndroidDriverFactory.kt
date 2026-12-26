package id.padel.shared.data.db

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import id.padel.db.PadelDb

/** Driver SQLite untuk Android (backed oleh framework SQLite). */
class AndroidDriverFactory(private val context: Context) {
    fun createDriver(): SqlDriver =
        AndroidSqliteDriver(PadelDb.Schema, context, "padel.db")
}

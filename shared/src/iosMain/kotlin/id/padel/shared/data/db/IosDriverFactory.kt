package id.padel.shared.data.db

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import id.padel.db.PadelDb

/** Driver SQLite untuk iOS (backed oleh framework SQLite). */
class IosDriverFactory {
    fun createDriver(): SqlDriver =
        NativeSqliteDriver(PadelDb.Schema, "padel.db")
}

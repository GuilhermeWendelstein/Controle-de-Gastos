
package com.example.controledegastos

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [GastoEntity::class],
    version = 3,
    exportSchema = false
)
abstract class GastoDatabase : RoomDatabase() {

    abstract fun gastoDao(): GastoDao

    companion object {

        @Volatile
        private var INSTANCE: GastoDatabase? = null

        // Adiciona a coluna da foto sem apagar os gastos existentes.
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE gastos ADD COLUMN fotoPath TEXT"
                )
            }
        }

        // Adiciona a moeda. Os gastos antigos continuam em reais.
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE gastos ADD COLUMN moeda TEXT NOT NULL DEFAULT 'BRL'"
                )
            }
        }

        fun getDatabase(context: Context): GastoDatabase {
            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GastoDatabase::class.java,
                    "controle_gastos_db"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3
                    )
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}

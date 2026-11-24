package org.sorasakistans.agentafoco.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "agentafoco.db"
        private const val DATABASE_VERSION = 1

        // Hero Table
        const val TABLE_HERO = "hero"
        const val COLUMN_HERO_ID = "id"
        const val COLUMN_HERO_NAME = "name"
        const val COLUMN_HERO_LEVEL = "level"
        const val COLUMN_HERO_EXP = "exp"
        const val COLUMN_HERO_GOLD = "gold"
        const val COLUMN_HERO_HP = "hp"
        const val COLUMN_HERO_ICON = "icon"

        // Missions Table
        const val TABLE_MISSIONS = "missions"
        const val COLUMN_MISSION_ID = "id"
        const val COLUMN_MISSION_TITLE = "title"
        const val COLUMN_MISSION_TYPE = "type"
        const val COLUMN_MISSION_APP_NAME = "app_name"
        const val COLUMN_MISSION_DAILY_LIMIT = "daily_limit"
        const val COLUMN_MISSION_XP_REWARD = "xp_reward"
        const val COLUMN_MISSION_GOLD_REWARD = "gold_reward"
        const val COLUMN_MISSION_COMPLETED = "is_completed"
        const val COLUMN_MISSION_STREAK = "streak"

        // Shop Items Table
        const val TABLE_SHOP = "shop_items"
        const val COLUMN_SHOP_ID = "id"
        const val COLUMN_SHOP_NAME = "name"
        const val COLUMN_SHOP_PRICE = "price"
        const val COLUMN_SHOP_ICON = "icon"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createHeroTable = """
            CREATE TABLE $TABLE_HERO (
                $COLUMN_HERO_ID INTEGER PRIMARY KEY,
                $COLUMN_HERO_NAME TEXT NOT NULL,
                $COLUMN_HERO_LEVEL INTEGER NOT NULL,
                $COLUMN_HERO_EXP INTEGER NOT NULL,
                $COLUMN_HERO_GOLD INTEGER NOT NULL,
                $COLUMN_HERO_HP REAL NOT NULL,
                $COLUMN_HERO_ICON TEXT
            )
        """.trimIndent()

        val createMissionsTable = """
            CREATE TABLE $TABLE_MISSIONS (
                $COLUMN_MISSION_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_MISSION_TITLE TEXT NOT NULL,
                $COLUMN_MISSION_TYPE TEXT NOT NULL,
                $COLUMN_MISSION_APP_NAME TEXT,
                $COLUMN_MISSION_DAILY_LIMIT INTEGER NOT NULL,
                $COLUMN_MISSION_XP_REWARD INTEGER NOT NULL,
                $COLUMN_MISSION_GOLD_REWARD INTEGER NOT NULL,
                $COLUMN_MISSION_COMPLETED INTEGER NOT NULL,
                $COLUMN_MISSION_STREAK INTEGER NOT NULL
            )
        """.trimIndent()

        val createShopTable = """
            CREATE TABLE $TABLE_SHOP (
                $COLUMN_SHOP_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_SHOP_NAME TEXT NOT NULL,
                $COLUMN_SHOP_PRICE INTEGER NOT NULL,
                $COLUMN_SHOP_ICON TEXT NOT NULL
            )
        """.trimIndent()

        db.execSQL(createHeroTable)
        db.execSQL(createMissionsTable)
        db.execSQL(createShopTable)

        // Insert default hero
        db.execSQL("INSERT INTO $TABLE_HERO ($COLUMN_HERO_ID, $COLUMN_HERO_NAME, $COLUMN_HERO_LEVEL, $COLUMN_HERO_EXP, $COLUMN_HERO_GOLD, $COLUMN_HERO_HP) VALUES (1, 'Aventurero', 1, 0, 50, 100.0)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_HERO")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_MISSIONS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SHOP")
        onCreate(db)
    }
}

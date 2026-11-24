package org.sorasakistans.agentafoco.data

import android.content.ContentValues
import android.content.Context

class GameRepository(context: Context) {
    private val dbHelper = DatabaseHelper(context)

    fun getHero(): Hero {
        val db = dbHelper.readableDatabase
        val cursor = db.query(DatabaseHelper.TABLE_HERO, null, "${DatabaseHelper.COLUMN_HERO_ID} = 1", null, null, null, null)
        var hero = Hero("Aventurero", 1, 0, 50, 100.0, null)
        if (cursor.moveToFirst()) {
            hero = Hero(
                name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_HERO_NAME)),
                level = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_HERO_LEVEL)),
                exp = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_HERO_EXP)),
                gold = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_HERO_GOLD)),
                hp = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_HERO_HP)),
                icon = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_HERO_ICON))
            )
        }
        cursor.close()
        return hero
    }

    fun updateHero(hero: Hero) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseHelper.COLUMN_HERO_NAME, hero.name)
            put(DatabaseHelper.COLUMN_HERO_LEVEL, hero.level)
            put(DatabaseHelper.COLUMN_HERO_EXP, hero.exp)
            put(DatabaseHelper.COLUMN_HERO_GOLD, hero.gold)
            put(DatabaseHelper.COLUMN_HERO_HP, hero.hp)
            put(DatabaseHelper.COLUMN_HERO_ICON, hero.icon)
        }
        db.update(DatabaseHelper.TABLE_HERO, values, "${DatabaseHelper.COLUMN_HERO_ID} = 1", null)
    }

    fun getMissions(): List<Mission> {
        val db = dbHelper.readableDatabase
        val cursor = db.query(DatabaseHelper.TABLE_MISSIONS, null, null, null, null, null, null)
        val missions = mutableListOf<Mission>()
        while (cursor.moveToNext()) {
            missions.add(
                Mission(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MISSION_ID)),
                    title = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MISSION_TITLE)),
                    type = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MISSION_TYPE)),
                    appName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MISSION_APP_NAME)),
                    dailyLimitMinutes = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MISSION_DAILY_LIMIT)),
                    xpReward = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MISSION_XP_REWARD)),
                    goldReward = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MISSION_GOLD_REWARD)),
                    isCompletedToday = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MISSION_COMPLETED)) == 1,
                    streak = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MISSION_STREAK))
                )
            )
        }
        cursor.close()
        return missions
    }

    fun insertMission(mission: Mission) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseHelper.COLUMN_MISSION_TITLE, mission.title)
            put(DatabaseHelper.COLUMN_MISSION_TYPE, mission.type)
            put(DatabaseHelper.COLUMN_MISSION_APP_NAME, mission.appName)
            put(DatabaseHelper.COLUMN_MISSION_DAILY_LIMIT, mission.dailyLimitMinutes)
            put(DatabaseHelper.COLUMN_MISSION_XP_REWARD, mission.xpReward)
            put(DatabaseHelper.COLUMN_MISSION_GOLD_REWARD, mission.goldReward)
            put(DatabaseHelper.COLUMN_MISSION_COMPLETED, if (mission.isCompletedToday) 1 else 0)
            put(DatabaseHelper.COLUMN_MISSION_STREAK, mission.streak)
        }
        db.insert(DatabaseHelper.TABLE_MISSIONS, null, values)
    }

    fun getShopItems(): List<ShopItem> {
        val db = dbHelper.readableDatabase
        val cursor = db.query(DatabaseHelper.TABLE_SHOP, null, null, null, null, null, null)
        val items = mutableListOf<ShopItem>()
        while (cursor.moveToNext()) {
            items.add(
                ShopItem(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_SHOP_ID)),
                    name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_SHOP_NAME)),
                    price = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_SHOP_PRICE)),
                    icon = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_SHOP_ICON))
                )
            )
        }
        cursor.close()
        return items
    }

    fun insertShopItem(item: ShopItem) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseHelper.COLUMN_SHOP_NAME, item.name)
            put(DatabaseHelper.COLUMN_SHOP_PRICE, item.price)
            put(DatabaseHelper.COLUMN_SHOP_ICON, item.icon)
        }
        db.insert(DatabaseHelper.TABLE_SHOP, null, values)
    }
}

package com.example.mobileship.data.local

import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.example.mobileship.data.local.dao.AiChatDao
import com.example.mobileship.data.local.dao.CityInfoDao
import com.example.mobileship.data.local.dao.CityNavigateDao
import com.example.mobileship.data.local.dao.ScheduleDao
import com.example.mobileship.data.local.entity.AiChatEntity
import com.example.mobileship.data.local.entity.CityInfoEntity
import com.example.mobileship.data.local.entity.CityNavigateEntity
import com.example.mobileship.data.local.entity.ScheduleCacheEntity

/**
 * Основная локальная база Room.
 * Хранит кеш расписания, историю ИИ-чата, информацию о городах и маршрут.
 * Данные авторизованного пользователя здесь не хранятся: для сессии используется DataStore.
 */
@Database(
    entities = [
        ScheduleCacheEntity::class,
        AiChatEntity::class,
        CityInfoEntity::class,
        CityNavigateEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    /** DAO кеша расписания. */
    abstract fun scheduleDao(): ScheduleDao

    /** DAO истории сообщений ИИ-чата. */
    abstract fun aiChatDao(): AiChatDao

    /** DAO справочника городов. */
    abstract fun cityInfoDao(): CityInfoDao

    /** DAO маршрута круиза. */
    abstract fun cityNavigateDao(): CityNavigateDao
}

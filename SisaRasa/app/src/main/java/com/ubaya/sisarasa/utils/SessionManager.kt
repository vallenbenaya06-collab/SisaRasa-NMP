package com.ubaya.sisarasa.utils

import android.content.Context
import com.ubaya.sisarasa.models.User

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("sisarasa_session", Context.MODE_PRIVATE)

    fun saveUser(user: User) {
        prefs.edit().apply {
            putBoolean(KEY_LOGGED_IN, true)
            putInt(KEY_ID, user.id)
            putString(KEY_NAME, user.name)
            putString(KEY_EMAIL, user.email)
            putString(KEY_PHONE, user.phone)
            putString(KEY_ROLE, user.role)
            putInt(KEY_MERCHANT_ID, user.merchant_id)
            putInt(KEY_MEALS, user.saved_meals_count)
            putFloat(KEY_KG, user.saved_food_kg.toFloat())
            putInt(KEY_PLASTIC, user.saved_plastic_count)
            putInt(KEY_MONEY, user.saved_money_idr)
            apply()
        }
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_LOGGED_IN, false)

    fun getUser(): User? {
        if (!isLoggedIn()) return null
        return User(
            id = prefs.getInt(KEY_ID, 0),
            name = prefs.getString(KEY_NAME, "") ?: "",
            email = prefs.getString(KEY_EMAIL, "") ?: "",
            phone = prefs.getString(KEY_PHONE, "") ?: "",
            role = prefs.getString(KEY_ROLE, "customer") ?: "customer",
            merchant_id = prefs.getInt(KEY_MERCHANT_ID, 0),
            saved_meals_count = prefs.getInt(KEY_MEALS, 0),
            saved_food_kg = prefs.getFloat(KEY_KG, 0f).toDouble(),
            saved_plastic_count = prefs.getInt(KEY_PLASTIC, 0),
            saved_money_idr = prefs.getInt(KEY_MONEY, 0)
        )
    }

    fun logout() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_LOGGED_IN = "is_logged_in"
        private const val KEY_ID = "user_id"
        private const val KEY_NAME = "user_name"
        private const val KEY_EMAIL = "user_email"
        private const val KEY_PHONE = "user_phone"
        private const val KEY_ROLE = "user_role"
        private const val KEY_MERCHANT_ID = "merchant_id"
        private const val KEY_MEALS = "saved_meals"
        private const val KEY_KG = "saved_kg"
        private const val KEY_PLASTIC = "saved_plastic"
        private const val KEY_MONEY = "saved_money"
    }
}

package com.ubaya.sisarasa.models

import java.io.Serializable

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String,
    val role: String,
    val merchant_id: Int = 0,
    val saved_meals_count: Int = 0,
    val saved_food_kg: Double = 0.0,
    val saved_plastic_count: Int = 0,
    val saved_money_idr: Int = 0
) : Serializable

package com.ubaya.sisarasa.models

import java.io.Serializable

data class Reservation(
    val id: Int,
    val pickup_code: String,
    val user_id: Int,
    val merchant_id: Int,
    val bag_id: Int,
    val quantity: Int,
    val payment_method: String,
    val pickup_eta: String,
    val use_own_container: Int,
    val allergy_note: String,
    val total_paid_idr: Int,
    val money_saved_idr: Int,
    val food_saved_kg: Double,
    var status: String,
    val created_at: String = "",
    val merchant_name: String = "",
    val merchant_address: String = "",
    val merchant_phone: String = "",
    val merchant_lat: Double = 0.0,
    val merchant_lng: Double = 0.0,
    val closing_time: String = "",
    val bag_name: String = "",
    val pickup_window: String = "",
    val bag_image_url: String = "",
    val customer_name: String = "",
    val customer_phone: String = ""
) : Serializable

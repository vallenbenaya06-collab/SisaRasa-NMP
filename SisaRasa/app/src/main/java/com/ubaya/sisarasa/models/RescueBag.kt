package com.ubaya.sisarasa.models

import java.io.Serializable

data class RescueBag(
    val id: Int,
    val merchant_id: Int,
    val bag_name: String,
    val description: String,
    val original_value_idr: Int,
    val rescue_price_idr: Int,
    val weight_kg: Double,
    var quota_available: Int,
    val production_time: String,
    val consume_before: String,
    val pickup_window: String,
    val allergens: String,
    val hygiene_verified: Int,
    val bag_image_url: String
) : Serializable {
    fun discountPercent(): Int {
        if (original_value_idr <= 0) return 0
        return (original_value_idr - rescue_price_idr) * 100 / original_value_idr
    }
}

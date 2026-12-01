package com.ubaya.sisarasa.models

import java.io.Serializable

data class Merchant(
    val id: Int,
    val name: String,
    val category: String,
    val city: String,
    val district: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val phone_store: String,
    val image_url: String,
    val is_halal: Int,
    val allows_byoc: Int,
    val byoc_discount_idr: Int,
    val closing_time: String,
    val rating: Double,
    val story: String,
    val total_quota: Int = 0,
    val lowest_price_idr: Int = 0,
    val max_discount_percent: Int = 0,
    // Week 11 Nested JSON Composition (1-to-Many)
    var rescue_bags: ArrayList<RescueBag> = arrayListOf()
) : Serializable

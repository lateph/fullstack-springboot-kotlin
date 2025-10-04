package com.fullstack.productmanagement.dto

import java.math.BigDecimal

data class ProductRequest(
    val title: String,
    val handle: String? = null,
    val vendor: String? = null,
    val productType: String? = null,
    val variants: List<VariantRequest> = emptyList()
)

data class VariantRequest(
    val id: Long? = null, // Include ID for updates
    val title: String? = null,
    val sku: String? = null,
    val price: BigDecimal,
    val compareAtPrice: BigDecimal? = null,
    val option1: String? = null,
    val option2: String? = null,
    val imageUrl: String? = null,
    val available: Boolean = true
)

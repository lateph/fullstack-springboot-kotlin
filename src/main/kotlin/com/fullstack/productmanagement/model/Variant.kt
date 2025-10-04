package com.fullstack.productmanagement.model

import java.math.BigDecimal
import java.time.LocalDateTime

data class Variant(
    val id: Long,
    val productId: Long,
    val title: String?,
    val sku: String?,
    val price: BigDecimal,
    val compareAtPrice: BigDecimal?,
    val option1: String?,
    val option2: String?,
    val imageUrl: String?,
    val available: Boolean = true,
    val createdAt: LocalDateTime? = null
)

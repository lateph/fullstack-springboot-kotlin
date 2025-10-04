package com.fullstack.productmanagement.dto

import com.fasterxml.jackson.annotation.JsonProperty
import java.time.OffsetDateTime

data class ProductApiResponse(
    val products: List<ProductDto>
)

data class ProductDto(
    val id: Long,
    val title: String,
    val handle: String?,
    val vendor: String?,
    @JsonProperty("product_type")
    val productType: String?,
    @JsonProperty("created_at")
    val createdAt: String?,
    @JsonProperty("updated_at")
    val updatedAt: String?,
    val variants: List<VariantDto> = emptyList()
)

data class VariantDto(
    val id: Long,
    val title: String?,
    val sku: String?,
    val price: String,
    @JsonProperty("compare_at_price")
    val compareAtPrice: String?,
    val option1: String?,
    val option2: String?,
    val available: Boolean = true,
    @JsonProperty("featured_image")
    val featuredImage: FeaturedImageDto?
)

data class FeaturedImageDto(
    val src: String?
)

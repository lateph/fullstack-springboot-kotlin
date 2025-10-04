package com.fullstack.productmanagement.dto

import com.fullstack.productmanagement.model.Product
import com.fullstack.productmanagement.model.Variant
import java.math.BigDecimal
import java.time.LocalDateTime

data class ProductResponse(
    val id: Long,
    val title: String,
    val handle: String?,
    val vendor: String?,
    val productType: String?,
    val createdAt: LocalDateTime?,
    val updatedAt: LocalDateTime?,
    val variants: List<VariantResponse> = emptyList()
) {
    companion object {
        fun from(product: Product, variants: List<Variant> = emptyList()): ProductResponse {
            return ProductResponse(
                id = product.id,
                title = product.title,
                handle = product.handle,
                vendor = product.vendor,
                productType = product.productType,
                createdAt = product.createdAt,
                updatedAt = product.updatedAt,
                variants = variants.map { VariantResponse.from(it) }
            )
        }
    }
}

data class VariantResponse(
    val id: Long,
    val productId: Long,
    val title: String?,
    val sku: String?,
    val price: BigDecimal,
    val compareAtPrice: BigDecimal?,
    val option1: String?,
    val option2: String?,
    val imageUrl: String?,
    val available: Boolean,
    val createdAt: LocalDateTime?
) {
    companion object {
        fun from(variant: Variant): VariantResponse {
            return VariantResponse(
                id = variant.id,
                productId = variant.productId,
                title = variant.title,
                sku = variant.sku,
                price = variant.price,
                compareAtPrice = variant.compareAtPrice,
                option1 = variant.option1,
                option2 = variant.option2,
                imageUrl = variant.imageUrl,
                available = variant.available,
                createdAt = variant.createdAt
            )
        }
    }
}

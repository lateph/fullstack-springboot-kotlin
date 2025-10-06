package com.fullstack.productmanagement.service

import com.fullstack.productmanagement.dto.PagedResult
import com.fullstack.productmanagement.dto.ProductRequest
import com.fullstack.productmanagement.dto.ProductResponse
import com.fullstack.productmanagement.model.Product
import com.fullstack.productmanagement.model.Variant
import com.fullstack.productmanagement.repository.ProductRepository
import com.fullstack.productmanagement.repository.VariantRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class ProductService(
    private val productRepository: ProductRepository,
    private val variantRepository: VariantRepository
) {

    fun getAllProducts(page: Int, size: Int): PagedResult<ProductResponse> {
        val products = productRepository.findAll(page, size)
        val responses = products.content.map { product ->
            val variants = variantRepository.findByProductId(product.id)
            ProductResponse.from(product, variants)
        }
        return PagedResult(
            content = responses,
            page = page,
            size = size,
            totalCount = products.totalCount,
            totalPages = products.totalPages
        )
    }

    fun getProductById(id: Long): ProductResponse? {
        val product = productRepository.findById(id) ?: return null
        val variants = variantRepository.findByProductId(id)
        return ProductResponse.from(product, variants)
    }

    @Transactional
    fun createProduct(request: ProductRequest): ProductResponse {
        val productId = System.currentTimeMillis() // Simple ID generation
        val now = LocalDateTime.now()

        val product = Product(
            id = productId,
            title = request.title,
            handle = request.handle,
            vendor = request.vendor,
            productType = request.productType,
            createdAt = now,
            updatedAt = now
        )

        productRepository.save(product)

        val variants = request.variants.mapIndexed { index, variantReq ->
            val variant = Variant(
                id = productId + index + 1, // Simple ID generation
                productId = productId,
                title = variantReq.title,
                sku = variantReq.sku,
                price = variantReq.price,
                compareAtPrice = variantReq.compareAtPrice,
                option1 = variantReq.option1,
                option2 = variantReq.option2,
                imageUrl = variantReq.imageUrl,
                available = variantReq.available,
                createdAt = now
            )
            variantRepository.save(variant)
            variant
        }

        return ProductResponse.from(product, variants)
    }

    @Transactional
    fun updateProduct(id: Long, request: ProductRequest): ProductResponse? {
        val existingProduct = productRepository.findById(id) ?: return null

        val updatedProduct = Product(
            id = id,
            title = request.title,
            handle = request.handle,
            vendor = request.vendor,
            productType = request.productType,
            createdAt = existingProduct.createdAt,
            updatedAt = LocalDateTime.now()
        )

        productRepository.save(updatedProduct)

        // Get existing variants
        val existingVariants = variantRepository.findByProductId(id)
        val existingVariantsMap = existingVariants.associateBy { it.id }

        // Update all variants from request
        val updatedVariants = request.variants.mapNotNull { variantReq ->
            // Match by ID if provided
            val variantId = variantReq.id
            val existingVariant = if (variantId != null) {
                existingVariantsMap[variantId]
            } else {
                null
            }

            if (existingVariant != null) {
                // Update existing variant
                val updatedVariant = Variant(
                    id = existingVariant.id,
                    productId = id,
                    title = variantReq.title,
                    sku = variantReq.sku,
                    price = variantReq.price,
                    compareAtPrice = variantReq.compareAtPrice,
                    option1 = variantReq.option1,
                    option2 = variantReq.option2,
                    imageUrl = variantReq.imageUrl ?: existingVariant.imageUrl, // Keep existing image if not provided
                    available = variantReq.available,
                    createdAt = existingVariant.createdAt
                )
                variantRepository.save(updatedVariant)
                updatedVariant
            } else {
                null
            }
        }

        // Get all current variants (some may not have been updated)
        val finalVariants = variantRepository.findByProductId(id)

        // Return product with all variants
        return ProductResponse.from(updatedProduct, finalVariants)
    }

    @Transactional
    fun deleteProduct(id: Long): Boolean {
        val rowsAffected = productRepository.deleteById(id)
        return rowsAffected > 0
    }

    fun searchProducts(query: String, page: Int, size: Int): PagedResult<ProductResponse> {
        val products = productRepository.search(query, page, size)
        val responses = products.content.map { product ->
            val variants = variantRepository.findByProductId(product.id)
            ProductResponse.from(product, variants)
        }
        return PagedResult(
            content = responses,
            page = page,
            size = size,
            totalCount = products.totalCount,
            totalPages = products.totalPages
        )
    }
}

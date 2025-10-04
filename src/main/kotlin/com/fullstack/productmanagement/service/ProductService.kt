package com.fullstack.productmanagement.service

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

    fun getAllProducts(): List<ProductResponse> {
        val products = productRepository.findAll()
        return products.map { product ->
            val variants = variantRepository.findByProductId(product.id)
            ProductResponse.from(product, variants)
        }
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

        // Update the first variant if provided
        val variants = variantRepository.findByProductId(id)
        if (request.variants.isNotEmpty() && variants.isNotEmpty()) {
            val variantReq = request.variants[0]
            val existingVariant = variants[0]

            val updatedVariant = Variant(
                id = existingVariant.id,
                productId = id,
                title = variantReq.title,
                sku = variantReq.sku,
                price = variantReq.price,
                compareAtPrice = variantReq.compareAtPrice,
                option1 = variantReq.option1,
                option2 = variantReq.option2,
                imageUrl = variantReq.imageUrl,
                available = variantReq.available,
                createdAt = existingVariant.createdAt
            )

            variantRepository.save(updatedVariant)

            return ProductResponse.from(updatedProduct, listOf(updatedVariant) + variants.drop(1))
        }

        return ProductResponse.from(updatedProduct, variants)
    }

    @Transactional
    fun deleteProduct(id: Long): Boolean {
        val rowsAffected = productRepository.deleteById(id)
        return rowsAffected > 0
    }

    fun searchProducts(query: String): List<ProductResponse> {
        val products = productRepository.search(query)
        return products.map { product ->
            val variants = variantRepository.findByProductId(product.id)
            ProductResponse.from(product, variants)
        }
    }
}

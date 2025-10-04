package com.fullstack.productmanagement.service

import com.fullstack.productmanagement.dto.ProductApiResponse
import com.fullstack.productmanagement.model.Product
import com.fullstack.productmanagement.model.Variant
import com.fullstack.productmanagement.repository.ProductRepository
import com.fullstack.productmanagement.repository.VariantRepository
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import org.springframework.web.client.RestTemplate
import java.math.BigDecimal
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

@Service
class ProductSyncService(
    private val productRepository: ProductRepository,
    private val variantRepository: VariantRepository,
    private val restTemplate: RestTemplate = RestTemplate()
) {
    private val logger = LoggerFactory.getLogger(ProductSyncService::class.java)
    private val apiUrl = "https://famme.no/products.json"

    @Scheduled(initialDelay = 0, fixedDelay = Long.MAX_VALUE)
    fun syncProducts() {
        logger.info("Starting product synchronization from $apiUrl")

        try {
            val response = restTemplate.getForObject(apiUrl, ProductApiResponse::class.java)

            if (response == null) {
                logger.error("Failed to fetch products: Response is null")
                return
            }

            val products = response.products.take(50)
            logger.info("Fetched ${products.size} products from API")

            var productCount = 0
            var variantCount = 0

            products.forEach { productDto ->
                // Save product
                val product = Product(
                    id = productDto.id,
                    title = productDto.title,
                    handle = productDto.handle,
                    vendor = productDto.vendor,
                    productType = productDto.productType,
                    createdAt = parseDateTime(productDto.createdAt),
                    updatedAt = parseDateTime(productDto.updatedAt)
                )
                productRepository.save(product)
                productCount++

                // Save variants
                productDto.variants.forEach { variantDto ->
                    val variant = Variant(
                        id = variantDto.id,
                        productId = productDto.id,
                        title = variantDto.title,
                        sku = variantDto.sku,
                        price = BigDecimal(variantDto.price),
                        compareAtPrice = variantDto.compareAtPrice?.let { BigDecimal(it) },
                        option1 = variantDto.option1,
                        option2 = variantDto.option2,
                        imageUrl = variantDto.featuredImage?.src,
                        available = variantDto.available,
                        createdAt = LocalDateTime.now()
                    )
                    variantRepository.save(variant)
                    variantCount++
                }
            }

            logger.info("Successfully saved $productCount products and $variantCount variants")
        } catch (e: Exception) {
            logger.error("Error syncing products: ${e.message}", e)
        }
    }

    private fun parseDateTime(dateTimeStr: String?): LocalDateTime? {
        if (dateTimeStr == null) return null
        return try {
            OffsetDateTime.parse(dateTimeStr, DateTimeFormatter.ISO_OFFSET_DATE_TIME).toLocalDateTime()
        } catch (e: Exception) {
            logger.warn("Failed to parse datetime: $dateTimeStr")
            null
        }
    }
}

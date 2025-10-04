package com.fullstack.productmanagement.repository

import com.fullstack.productmanagement.model.Variant
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.Timestamp

@Repository
class VariantRepository(private val jdbcClient: JdbcClient) {

    fun save(variant: Variant) {
        jdbcClient.sql(
            """
            INSERT INTO variants (id, product_id, title, sku, price, compare_at_price, option1, option2, image_url, available, created_at)
            VALUES (:id, :productId, :title, :sku, :price, :compareAtPrice, :option1, :option2, :imageUrl, :available, :createdAt)
            ON CONFLICT (id) DO UPDATE SET
                title = EXCLUDED.title,
                sku = EXCLUDED.sku,
                price = EXCLUDED.price,
                compare_at_price = EXCLUDED.compare_at_price,
                option1 = EXCLUDED.option1,
                option2 = EXCLUDED.option2,
                image_url = EXCLUDED.image_url,
                available = EXCLUDED.available
            """.trimIndent()
        )
            .param("id", variant.id)
            .param("productId", variant.productId)
            .param("title", variant.title)
            .param("sku", variant.sku)
            .param("price", variant.price)
            .param("compareAtPrice", variant.compareAtPrice)
            .param("option1", variant.option1)
            .param("option2", variant.option2)
            .param("imageUrl", variant.imageUrl)
            .param("available", variant.available)
            .param("createdAt", variant.createdAt?.let { Timestamp.valueOf(it) })
            .update()
    }

    fun findByProductId(productId: Long): List<Variant> {
        return jdbcClient.sql("SELECT * FROM variants WHERE product_id = :productId")
            .param("productId", productId)
            .query { rs, _ ->
                Variant(
                    id = rs.getLong("id"),
                    productId = rs.getLong("product_id"),
                    title = rs.getString("title"),
                    sku = rs.getString("sku"),
                    price = rs.getBigDecimal("price"),
                    compareAtPrice = rs.getBigDecimal("compare_at_price"),
                    option1 = rs.getString("option1"),
                    option2 = rs.getString("option2"),
                    imageUrl = rs.getString("image_url"),
                    available = rs.getBoolean("available"),
                    createdAt = rs.getTimestamp("created_at")?.toLocalDateTime()
                )
            }
            .list()
    }

    fun findAll(): List<Variant> {
        return jdbcClient.sql("SELECT * FROM variants")
            .query { rs, _ ->
                Variant(
                    id = rs.getLong("id"),
                    productId = rs.getLong("product_id"),
                    title = rs.getString("title"),
                    sku = rs.getString("sku"),
                    price = rs.getBigDecimal("price"),
                    compareAtPrice = rs.getBigDecimal("compare_at_price"),
                    option1 = rs.getString("option1"),
                    option2 = rs.getString("option2"),
                    imageUrl = rs.getString("image_url"),
                    available = rs.getBoolean("available"),
                    createdAt = rs.getTimestamp("created_at")?.toLocalDateTime()
                )
            }
            .list()
    }
}

package com.fullstack.productmanagement.repository

import com.fullstack.productmanagement.model.Product
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.Timestamp

@Repository
class ProductRepository(private val jdbcClient: JdbcClient) {

    fun save(product: Product) {
        jdbcClient.sql(
            """
            INSERT INTO products (id, title, handle, vendor, product_type, created_at, updated_at)
            VALUES (:id, :title, :handle, :vendor, :productType, :createdAt, :updatedAt)
            ON CONFLICT (id) DO UPDATE SET
                title = EXCLUDED.title,
                handle = EXCLUDED.handle,
                vendor = EXCLUDED.vendor,
                product_type = EXCLUDED.product_type,
                updated_at = EXCLUDED.updated_at
            """.trimIndent()
        )
            .param("id", product.id)
            .param("title", product.title)
            .param("handle", product.handle)
            .param("vendor", product.vendor)
            .param("productType", product.productType)
            .param("createdAt", product.createdAt?.let { Timestamp.valueOf(it) })
            .param("updatedAt", product.updatedAt?.let { Timestamp.valueOf(it) })
            .update()
    }

    fun findAll(): List<Product> {
        return jdbcClient.sql("SELECT * FROM products ORDER BY created_at DESC")
            .query { rs, _ ->
                Product(
                    id = rs.getLong("id"),
                    title = rs.getString("title"),
                    handle = rs.getString("handle"),
                    vendor = rs.getString("vendor"),
                    productType = rs.getString("product_type"),
                    createdAt = rs.getTimestamp("created_at")?.toLocalDateTime(),
                    updatedAt = rs.getTimestamp("updated_at")?.toLocalDateTime()
                )
            }
            .list()
    }

    fun findById(id: Long): Product? {
        return jdbcClient.sql("SELECT * FROM products WHERE id = :id")
            .param("id", id)
            .query { rs, _ ->
                Product(
                    id = rs.getLong("id"),
                    title = rs.getString("title"),
                    handle = rs.getString("handle"),
                    vendor = rs.getString("vendor"),
                    productType = rs.getString("product_type"),
                    createdAt = rs.getTimestamp("created_at")?.toLocalDateTime(),
                    updatedAt = rs.getTimestamp("updated_at")?.toLocalDateTime()
                )
            }
            .optional()
            .orElse(null)
    }

    fun search(query: String): List<Product> {
        val searchPattern = "%$query%"
        return jdbcClient.sql(
            """
            SELECT * FROM products
            WHERE LOWER(title) LIKE LOWER(:query)
               OR LOWER(vendor) LIKE LOWER(:query)
               OR LOWER(product_type) LIKE LOWER(:query)
               OR LOWER(handle) LIKE LOWER(:query)
            ORDER BY created_at DESC
            """.trimIndent()
        )
            .param("query", searchPattern)
            .query { rs, _ ->
                Product(
                    id = rs.getLong("id"),
                    title = rs.getString("title"),
                    handle = rs.getString("handle"),
                    vendor = rs.getString("vendor"),
                    productType = rs.getString("product_type"),
                    createdAt = rs.getTimestamp("created_at")?.toLocalDateTime(),
                    updatedAt = rs.getTimestamp("updated_at")?.toLocalDateTime()
                )
            }
            .list()
    }

    fun deleteById(id: Long): Int {
        return jdbcClient.sql("DELETE FROM products WHERE id = :id")
            .param("id", id)
            .update()
    }

    fun deleteAll() {
        jdbcClient.sql("DELETE FROM products").update()
    }
}

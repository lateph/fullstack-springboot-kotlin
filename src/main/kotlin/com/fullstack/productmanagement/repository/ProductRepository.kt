package com.fullstack.productmanagement.repository

import com.fullstack.productmanagement.dto.PagedResult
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

    fun findAll(page: Int, size: Int): PagedResult<Product> {
        val offset = page * size

        val totalCount: Long = jdbcClient.sql("SELECT COUNT(*) FROM products")
            .query { rs, _ -> rs.getLong(1) }
            .single()

        val products = jdbcClient.sql("SELECT * FROM products ORDER BY created_at DESC LIMIT :size OFFSET :offset")
            .param("size", size)
            .param("offset", offset)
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

        val totalPages = if (totalCount == 0L) 1 else ((totalCount + size - 1) / size).toInt()

        return PagedResult(
            content = products,
            page = page,
            size = size,
            totalCount = totalCount,
            totalPages = totalPages
        )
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

    fun search(query: String, page: Int, size: Int): PagedResult<Product> {
        val searchPattern = "%$query%"
        val offset = page * size

        val totalCount: Long = jdbcClient.sql("SELECT COUNT(*) FROM products WHERE LOWER(title) LIKE LOWER(:query) OR LOWER(vendor) LIKE LOWER(:query) OR LOWER(product_type) LIKE LOWER(:query) OR LOWER(handle) LIKE LOWER(:query)".trimMargin().trim())
            .param("query", searchPattern)
            .query { rs, _ -> rs.getLong(1) }
            .single()

        val products = jdbcClient.sql(
            """
            SELECT * FROM products
            WHERE LOWER(title) LIKE LOWER(:query)
               OR LOWER(vendor) LIKE LOWER(:query)
               OR LOWER(product_type) LIKE LOWER(:query)
               OR LOWER(handle) LIKE LOWER(:query)
            ORDER BY created_at DESC
            LIMIT :size OFFSET :offset
            """.trimIndent()
        )
            .param("query", searchPattern)
            .param("size", size)
            .param("offset", offset)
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

        val totalPages = if (totalCount == 0L) 1 else ((totalCount + size - 1) / size).toInt()

        return PagedResult(
            content = products,
            page = page,
            size = size,
            totalCount = totalCount,
            totalPages = totalPages
        )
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

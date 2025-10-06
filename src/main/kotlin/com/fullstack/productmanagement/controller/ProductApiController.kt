package com.fullstack.productmanagement.controller

import com.fullstack.productmanagement.dto.PagedResult
import com.fullstack.productmanagement.dto.ProductRequest
import com.fullstack.productmanagement.dto.ProductResponse
import com.fullstack.productmanagement.service.ProductService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/products")
class ProductApiController(
    private val productService: ProductService
) {

    @GetMapping
    fun getAllProducts(): ResponseEntity<PagedResult<ProductResponse>> {
        val products = productService.getAllProducts(0, 10)
        return ResponseEntity.ok(products)
    }

    @GetMapping("/{id}")
    fun getProductById(@PathVariable id: Long): ResponseEntity<ProductResponse> {
        val product = productService.getProductById(id)
        return if (product != null) {
            ResponseEntity.ok(product)
        } else {
            ResponseEntity.notFound().build()
        }
    }

    @PostMapping
    fun createProduct(@RequestBody request: ProductRequest): ResponseEntity<ProductResponse> {
        val product = productService.createProduct(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(product)
    }

    @PutMapping("/{id}")
    fun updateProduct(
        @PathVariable id: Long,
        @RequestBody request: ProductRequest
    ): ResponseEntity<ProductResponse> {
        val product = productService.updateProduct(id, request)
        return if (product != null) {
            ResponseEntity.ok(product)
        } else {
            ResponseEntity.notFound().build()
        }
    }

    @DeleteMapping("/{id}")
    fun deleteProduct(@PathVariable id: Long): ResponseEntity<Void> {
        val deleted = productService.deleteProduct(id)
        return if (deleted) {
            ResponseEntity.noContent().build()
        } else {
            ResponseEntity.notFound().build()
        }
    }

    @GetMapping("/search")
    fun searchProducts(@RequestParam q: String): ResponseEntity<PagedResult<ProductResponse>> {
        val products = productService.searchProducts(q, 0, 10)
        return ResponseEntity.ok(products)
    }
}

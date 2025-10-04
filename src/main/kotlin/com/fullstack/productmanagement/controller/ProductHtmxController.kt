package com.fullstack.productmanagement.controller

import com.fullstack.productmanagement.service.ProductService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*

@Controller
class ProductHtmxController(
    private val productService: ProductService
) {

    /**
     * Main page - serves the index.html template
     */
    @GetMapping("/")
    fun index(): String {
        return "index"
    }

    /**
     * HTMX endpoint - returns HTML fragment of all products
     */
    @GetMapping("/htmx/products")
    fun getAllProducts(model: Model): String {
        val products = productService.getAllProducts()
        model.addAttribute("products", products)
        return "fragments/product-rows :: product-rows"
    }

    /**
     * HTMX endpoint - returns HTML fragment of search results
     */
    @GetMapping("/htmx/products/search")
    fun searchProducts(@RequestParam(required = false) q: String?, model: Model): String {
        val products = if (q.isNullOrBlank()) {
            productService.getAllProducts()
        } else {
            productService.searchProducts(q)
        }
        model.addAttribute("products", products)
        return "fragments/product-rows :: product-rows"
    }

    /**
     * HTMX endpoint - deletes product and returns empty response (HTMX will remove the row)
     */
    @DeleteMapping("/htmx/products/{id}")
    @ResponseBody
    fun deleteProduct(@PathVariable id: Long): String {
        productService.deleteProduct(id)
        // Return empty string - HTMX will swap this with the row (removing it)
        return ""
    }
}

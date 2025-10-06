package com.fullstack.productmanagement.controller

import com.fullstack.productmanagement.dto.ProductRequest
import com.fullstack.productmanagement.dto.VariantRequest
import com.fullstack.productmanagement.service.ProductService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*
import jakarta.servlet.http.HttpServletRequest
import java.math.BigDecimal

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
    fun getAllProducts(@RequestParam(defaultValue = "0") page: Int , model: Model): String {
        val size = 10;
        val products = productService.getAllProducts(page, size)
        model.addAttribute("products", products.content)
        model.addAttribute("page", page)
        model.addAttribute("totalPages", products.totalPages)
//        model.addAttribute("query", q ?: "")
        model.addAttribute("prevUrl", "/htmx/products?page=${page - 1}")
        model.addAttribute("nextUrl", "/htmx/products?page=${page + 1}")
        return "fragments/product-rows :: product-rows"
    }

    /**
     * HTMX endpoint - returns HTML fragment of search results
     */
    @GetMapping("/htmx/products/search")
    fun searchProducts(@RequestParam(required = false) q: String?, @RequestParam(defaultValue = "0") page: Int, model: Model): String {
        val size = 10;
        val products = if (q.isNullOrBlank()) {
            productService.getAllProducts(page, size)
        } else {
            productService.searchProducts(q, page, size)
        }
        model.addAttribute("products", products)
        model.addAttribute("products", products.content)
        model.addAttribute("page", page)
        model.addAttribute("totalPages", products.totalPages)
//        model.addAttribute("query", q ?: "")
        model.addAttribute("prevUrl", "/htmx/products/search?page=${page - 1}&q=${q}")
        model.addAttribute("nextUrl", "/htmx/products/search?page=${page + 1}&q=${q}")
        return "fragments/product-rows :: product-rows"
    }

    /**
     * HTMX endpoint - creates a product and returns HTML fragment of the new product row
     */
    @PostMapping("/htmx/products")
    fun createProduct(
        @RequestParam title: String,
        @RequestParam(required = false) handle: String?,
        @RequestParam(required = false) vendor: String?,
        @RequestParam(required = false) productType: String?,
        @RequestParam("variants[0].title", required = false) variantTitle: String?,
        @RequestParam("variants[0].sku", required = false) variantSku: String?,
        @RequestParam("variants[0].price") variantPrice: BigDecimal,
        @RequestParam("variants[0].compareAtPrice", required = false) variantCompareAtPrice: BigDecimal?,
        @RequestParam("variants[0].option1", required = false) variantOption1: String?,
        @RequestParam("variants[0].option2", required = false) variantOption2: String?,
        @RequestParam("variants[0].imageUrl", required = false) variantImageUrl: String?,
        @RequestParam("variants[0].available", defaultValue = "false") variantAvailable: Boolean,
        model: Model
    ): String {
        // Build variant request
        val variantRequest = VariantRequest(
            title = variantTitle,
            sku = variantSku,
            price = variantPrice,
            compareAtPrice = variantCompareAtPrice,
            option1 = variantOption1,
            option2 = variantOption2,
            imageUrl = variantImageUrl,
            available = variantAvailable
        )

        // Build product request
        val productRequest = ProductRequest(
            title = title,
            handle = handle,
            vendor = vendor,
            productType = productType,
            variants = listOf(variantRequest)
        )

        // Create the product
        val newProduct = productService.createProduct(productRequest)

        // Return single product row fragment
        model.addAttribute("products", listOf(newProduct))
        return "fragments/product-rows :: product-rows"
    }

    /**
     * HTMX endpoint - loads edit form with product data
     */
    @GetMapping("/htmx/products/{id}/edit")
    fun getEditForm(@PathVariable id: Long, model: Model): String {
        val product = productService.getProductById(id)
        model.addAttribute("product", product)
        return "fragments/edit-product-form :: edit-form"
    }

    /**
     * HTMX endpoint - loads variant details for viewing
     */
    @GetMapping("/htmx/products/{id}/variants")
    fun getVariantDetails(@PathVariable id: Long, model: Model): String {
        val product = productService.getProductById(id)
        val variants = product?.variants ?: emptyList()
        model.addAttribute("variants", variants)
        return "fragments/variant-details :: variant-details"
    }

    /**
     * HTMX endpoint - updates a product and refreshes the table
     */
    @PutMapping("/htmx/products/{id}")
    @ResponseBody
    fun updateProduct(
        @PathVariable id: Long,
        request: HttpServletRequest
    ): String {
        val title = request.getParameter("title")
        val handle = request.getParameter("handle")
        val vendor = request.getParameter("vendor")
        val productType = request.getParameter("productType")

        // Parse all variants from request parameters
        val variants = parseVariantsFromRequest(request)

        // Build product request
        val productRequest = ProductRequest(
            title = title,
            handle = handle,
            vendor = vendor,
            productType = productType,
            variants = variants
        )

        // Update the product
        productService.updateProduct(id, productRequest)

        // Return empty string - will trigger table refresh via HTMX event
        return ""
    }

    /**
     * Helper function to parse all variants from request parameters
     */
    private fun parseVariantsFromRequest(request: HttpServletRequest): List<VariantRequest> {
        val parameterMap = request.parameterMap

        // Find all variant indices
        val variantIndices = parameterMap.keys
            .mapNotNull { key ->
                val match = Regex("variants\\[(\\d+)]").find(key)
                match?.groupValues?.get(1)?.toIntOrNull()
            }
            .distinct()
            .sorted()

        return variantIndices.mapNotNull { index ->
            val priceStr = request.getParameter("variants[$index].price")
            if (priceStr.isNullOrBlank()) {
                null // Skip variants without price
            } else {
                VariantRequest(
                    id = request.getParameter("variants[$index].id")?.toLongOrNull(),
                    title = request.getParameter("variants[$index].title"),
                    sku = request.getParameter("variants[$index].sku"),
                    price = priceStr.toBigDecimalOrNull() ?: BigDecimal.ZERO,
                    compareAtPrice = request.getParameter("variants[$index].compareAtPrice")?.toBigDecimalOrNull(),
                    option1 = request.getParameter("variants[$index].option1"),
                    option2 = request.getParameter("variants[$index].option2"),
                    imageUrl = request.getParameter("variants[$index].imageUrl"),
                    available = request.getParameter("variants[$index].available") == "true"
                )
            }
        }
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

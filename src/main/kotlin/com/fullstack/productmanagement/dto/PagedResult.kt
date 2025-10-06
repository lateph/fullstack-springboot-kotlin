package com.fullstack.productmanagement.dto

data class PagedResult<T>(
    val content: List<T> = emptyList(),
    val page: Int = 0,
    val size: Int = 10,
    val totalCount: Long = 0,
    val totalPages: Int = 0
)
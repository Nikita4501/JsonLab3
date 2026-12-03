package com.example.jsonlab3

import kotlinx.serialization.Serializable

@Serializable
data class Supplier(
    val company: String,
    val city: String = "—"
)

@Serializable
data class Product(
    val id: Int,
    val name: String,
    val price: Int,
    val available: Boolean = true,
    val supplier: Supplier? = null,
    val colors: List<String> = emptyList()
)

@Serializable
data class ProductResponse(
    val products: List<Product>,
    val total: Int
)

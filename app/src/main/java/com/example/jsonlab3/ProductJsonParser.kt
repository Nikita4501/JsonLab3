package com.example.jsonlab3

import kotlinx.serialization.json.Json

class ProductJsonParser {

    val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        coerceInputValues = true
    }

    fun parse(text: String): ProductResponse =
        json.decodeFromString<ProductResponse>(text)

    fun toJson(response: ProductResponse): String =
        json.encodeToString(ProductResponse.serializer(), response)
}

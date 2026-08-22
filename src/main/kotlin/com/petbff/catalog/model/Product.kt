package com.petbff.catalog.model

data class Product(
    val id: String,
    val name: String,
    val category: String,          // "racao" | "brinquedo" | "suplemento" | "higiene" | "acessorio"
    val species: List<String>,     // espécies para as quais o produto é indicado
    val lifeStage: List<String>,   // "filhote" | "adulto" | "senior"
    val price: Double,
    val tags: List<String> = emptyList(), // ex: "articulacao", "dental", "porte_pequeno"
    val imageUrl: String
)

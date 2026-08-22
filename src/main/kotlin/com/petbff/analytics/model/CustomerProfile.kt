package com.petbff.analytics.model

/**
 * Representa um pet do tutor, com dados que normalmente viriam
 * de um serviço de analytics/CRM (idade, raça, histórico de saúde, etc).
 */
data class Pet(
    val id: String,
    val name: String,
    val species: String,        // "dog" | "cat"
    val breed: String?,
    val ageMonths: Int,
    val weightKg: Double?,
    val healthNotes: List<String> = emptyList() // ex: "articulacao_sensivel", "castrado"
)

data class PurchaseItem(
    val productId: String,
    val purchasedAt: String,    // ISO date, simplificado como String para a POC
    val quantity: Int
)

/**
 * Sinal de comportamento de navegação, também simulando dados de analytics
 * (ex.: eventos de clique, busca, tempo em categoria).
 */
data class BrowsingSignal(
    val type: String,           // "viewed_category" | "searched" | "abandoned_cart"
    val value: String,
    val weight: Double = 1.0    // relevância do sinal, 0..1
)

data class CustomerProfile(
    val customerId: String,
    val name: String,
    val pets: List<Pet>,
    val lastPurchases: List<PurchaseItem>,
    val browsingSignals: List<BrowsingSignal>
)

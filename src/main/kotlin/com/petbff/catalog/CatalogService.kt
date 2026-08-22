package com.petbff.catalog

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.petbff.catalog.model.Product
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Service

@Service
class CatalogService {

    private val mapper = jacksonObjectMapper()

    private val products: List<Product> by lazy {
        val resource = ClassPathResource("mocks/products.json")
        mapper.readValue(resource.inputStream)
    }

    fun all(): List<Product> = products

    fun byIds(ids: List<String>): List<Product> = products.filter { it.id in ids }

    fun filter(
        species: String? = null,
        lifeStage: String? = null,
        category: String? = null
    ): List<Product> = products.filter { p ->
        (species == null || species in p.species) &&
            (lifeStage == null || lifeStage in p.lifeStage) &&
            (category == null || category == p.category)
    }
}

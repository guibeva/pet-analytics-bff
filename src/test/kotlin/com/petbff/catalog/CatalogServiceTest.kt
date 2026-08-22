package com.petbff.catalog

import kotlin.test.Test
import kotlin.test.assertTrue

class CatalogServiceTest {

    private val service = CatalogService()

    @Test
    fun `filtra produtos por especie e fase de vida`() {
        val result = service.filter(species = "cat", lifeStage = "senior")

        assertTrue(result.isNotEmpty())
        assertTrue(result.all { "cat" in it.species && "senior" in it.lifeStage })
    }

    @Test
    fun `busca por ids retorna apenas produtos existentes`() {
        val result = service.byIds(listOf("racao-senior-gato", "id-que-nao-existe"))

        assertTrue(result.size == 1)
        assertTrue(result.first().id == "racao-senior-gato")
    }
}

package com.petbff.agent

import com.petbff.analytics.AnalyticsService
import com.petbff.catalog.CatalogService
import org.springframework.ai.tool.annotation.Tool
import org.springframework.ai.tool.annotation.ToolParam
import org.springframework.stereotype.Component

/**
 * Conjunto de "tools" (function calling) que o agente pode invocar
 * durante o raciocínio para buscar dados reais antes de montar a tela.
 *
 * Em vez de jogar TODO o catálogo e histórico no prompt (caro e sujeito
 * a ruído), deixamos o próprio modelo decidir quais consultas fazer -
 * isso é o que caracteriza um "agente" e não apenas um prompt fixo.
 */
@Component
class ScreenAgentTools(
    private val analyticsService: AnalyticsService,
    private val catalogService: CatalogService
) {

    @Tool(description = "Retorna o perfil completo do tutor: pets cadastrados (espécie, raça, idade, notas de saúde), últimas compras e sinais de navegação/comportamento coletados por analytics.")
    fun getCustomerProfile(
        @ToolParam(description = "Identificador do cliente/tutor") customerId: String
    ) = analyticsService.getProfile(customerId)
        ?: "Cliente não encontrado para o id informado."

    @Tool(description = "Busca produtos do catálogo, podendo filtrar por espécie do animal (dog/cat), fase de vida (filhote/adulto/senior) e categoria (racao, brinquedo, suplemento, higiene, acessorio). Passe null nos filtros que não quiser aplicar.")
    fun searchProducts(
        @ToolParam(description = "Espécie: dog ou cat. Opcional.", required = false) species: String?,
        @ToolParam(description = "Fase de vida: filhote, adulto ou senior. Opcional.", required = false) lifeStage: String?,
        @ToolParam(description = "Categoria: racao, brinquedo, suplemento, higiene ou acessorio. Opcional.", required = false) category: String?
    ) = catalogService.filter(species = species, lifeStage = lifeStage, category = category)

    @Tool(description = "Busca detalhes de produtos específicos pelo id, útil para validar se um id que o agente quer recomendar realmente existe no catálogo.")
    fun getProductsByIds(
        @ToolParam(description = "Lista de ids de produto") ids: List<String>
    ) = catalogService.byIds(ids)
}

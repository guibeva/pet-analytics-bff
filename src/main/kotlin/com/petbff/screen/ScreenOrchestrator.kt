package com.petbff.screen

import com.petbff.agent.ScreenAgentService
import com.petbff.analytics.AnalyticsService
import com.petbff.contract.ScreenResponse
import com.petbff.contract.ScreenSection
import com.petbff.contract.SectionType
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class ScreenOrchestrator(
    private val agentService: ScreenAgentService,
    private val analyticsService: AnalyticsService
) {

    private val log = LoggerFactory.getLogger(ScreenOrchestrator::class.java)

    fun buildScreen(customerId: String): ScreenResponse {
        val profile = analyticsService.getProfile(customerId)
            ?: throw NoSuchElementException("Cliente '$customerId' não encontrado")

        val sections = try {
            val draft = agentService.generateScreen(customerId)
            draft.sections.ifEmpty { fallbackSections(profile.name) }
        } catch (ex: Exception) {
            // Numa POC pública, uma falha de API (rate limit, chave ausente, etc.)
            // não deveria derrubar a demo - caímos para uma tela mínima.
            log.warn("Falha ao gerar tela via agente de IA para {}: {}", customerId, ex.message)
            fallbackSections(profile.name)
        }

        return ScreenResponse(
            customerId = customerId,
            generatedAt = Instant.now().toString(),
            sections = sections
        )
    }

    private fun fallbackSections(customerName: String): List<ScreenSection> = listOf(
        ScreenSection(
            type = SectionType.BANNER,
            title = "Bem-vindo(a) de volta, $customerName!",
            reason = "Tela padrão exibida porque o agente de IA não pôde ser consultado no momento.",
            ctaLabel = "Ver catálogo"
        )
    )
}

package com.petbff.agent

import com.petbff.contract.ScreenSection
import org.springframework.ai.chat.client.ChatClient
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor
import org.springframework.stereotype.Service

/**
 * Estrutura intermediária que o modelo preenche. Deixamos de fora
 * customerId/generatedAt porque isso é responsabilidade do BFF,
 * não do agente - reduz o espaço de erro do modelo.
 */
data class AgentScreenDraft(
    val sections: List<ScreenSection>
)

private const val SYSTEM_PROMPT = """
Você é um agente especialista em personalização de e-commerce pet.

Seu objetivo: montar a tela inicial (home) de um app de venda de produtos
para pets, decidindo QUAIS seções mostrar, EM QUE ORDEM e QUAIS produtos
recomendar, com base nos dados reais do tutor e dos pets.

Regras de raciocínio:
1. Sempre comece chamando a ferramenta de perfil do cliente para entender
   quantos pets ele tem, espécie, idade e histórico.
2. Use a idade do pet em meses para inferir a fase de vida:
   - até 12 meses: "filhote"
   - de 13 a 84 meses (7 anos): "adulto"
   - acima de 84 meses: "senior"
3. Busque produtos no catálogo usando a ferramenta de busca, filtrando por
   espécie e fase de vida sempre que possível, em vez de adivinhar ids.
4. Priorize sinais de comportamento recentes (browsingSignals) e notas de
   saúde (healthNotes) para justificar recomendações mais específicas
   (ex.: pet com nota "articulacao_sensivel" -> suplemento de articulação).
5. Se o tutor tiver mais de um pet, pode gerar uma seção por pet quando
   fizer sentido, mas não exagere: no máximo 4 seções no total.
6. NUNCA invente um productId. Só use ids retornados pelas ferramentas de
   catálogo.
7. Preencha sempre o campo "reason" de cada seção, em português, explicando
   de forma objetiva por que aquela seção/aqueles produtos foram escolhidos
   (isso será mostrado como transparência do algoritmo).
8. Responda SOMENTE com o JSON estruturado solicitado - sem texto extra.
"""

@Service
class ScreenAgentService(
    chatClientBuilder: ChatClient.Builder,
    private val tools: ScreenAgentTools
) {

    private val chatClient: ChatClient = chatClientBuilder
        .defaultSystem(SYSTEM_PROMPT)
        .defaultAdvisors(SimpleLoggerAdvisor())
        .build()

    fun generateScreen(customerId: String): AgentScreenDraft {
        val userMessage = """
            Monte a tela inicial personalizada para o cliente de id "$customerId".
            Use as ferramentas disponíveis para buscar o perfil real e os
            produtos reais antes de responder.
        """.trimIndent()

        return chatClient.prompt()
            .user(userMessage)
            .tools(tools)
            .call()
            .entity(AgentScreenDraft::class.java)
            ?: AgentScreenDraft(sections = emptyList())
    }
}

package com.petbff.contract

/**
 * Contrato da tela (Server-Driven UI).
 * O agente de IA é instruído a preencher exatamente esta estrutura.
 * O app cliente só precisa saber renderizar cada "type" de seção -
 * quem decide CONTEÚDO e ORDEM é o agente, com base no perfil do pet/tutor.
 */
data class ScreenResponse(
    val customerId: String,
    val generatedAt: String,
    val sections: List<ScreenSection>
)

data class ScreenSection(
    val type: SectionType,
    val title: String,
    val subtitle: String? = null,
    /**
     * Explicação em linguagem natural de por que o agente decidiu
     * incluir esta seção. Ótimo para transparência/demo (mostra o
     * "raciocínio" do agente na tela ou em um tooltip de debug).
     */
    val reason: String,
    val productIds: List<String> = emptyList(),
    val ctaLabel: String? = null
)

enum class SectionType {
    BANNER,       // destaque único, ex: "Seu pet está entrando na fase adulta"
    CAROUSEL,     // lista de produtos recomendados
    PROMOTION,    // oferta baseada em histórico de compra
    REMINDER      // lembrete de recompra (ex: ração acabando)
}

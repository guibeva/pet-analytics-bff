# 🐾 Pet Analytics BFF — Tela de venda montada por um agente de IA

POC de um **BFF (Backend for Frontend)** em **Kotlin + Spring Boot + Spring AI**, onde um
**agente de IA (Claude)** analisa dados de analytics de um tutor de pet (espécie, idade,
histórico de compras, sinais de navegação) e **monta dinamicamente o JSON de uma tela de
vendas** — decidindo quais seções mostrar, em que ordem, e quais produtos recomendar.

> Não é uma regra de negócio fixa tipo `if (idade > 84) mostrarSuplemento()`.
> É o agente que **raciocina** sobre os dados, chama ferramentas (function calling) para
> buscar perfil e catálogo, e devolve uma tela pronta — com o **porquê** de cada recomendação.

---

## 💡 A ideia

Em vez do backend devolver uma lista fixa de produtos, ele devolve uma **tela orientada a
servidor (Server-Driven UI)**: um JSON com seções tipadas (banner, carrossel, promoção,
lembrete), onde o **conteúdo de cada seção é decidido pelo agente** com base no perfil real
do pet.

```
Cliente pede: GET /screen/cust-002
                    │
                    ▼
        ┌───────────────────────┐
        │   Screen Controller    │
        └───────────┬────────────┘
                    ▼
        ┌───────────────────────┐
        │  Screen Orchestrator   │  → busca perfil (fallback se IA falhar)
        └───────────┬────────────┘
                    ▼
        ┌───────────────────────┐
        │   Agente de IA (Claude) │
        │   via Spring AI          │
        └───────────┬────────────┘
             chama tools ▼
   ┌─────────────────────┴─────────────────────┐
   │                                             │
┌──▼─────────────┐                    ┌──────────▼─────────┐
│ AnalyticsService │                    │   CatalogService     │
│ (perfil do pet)  │                    │   (produtos)          │
└──────────────────┘                    └───────────────────────┘
                    │
                    ▼
        JSON da tela pronto, com "reason"
        explicando cada recomendação
```

## 🧠 Como o agente decide

O agente **não recebe** o catálogo inteiro nem o histórico do cliente direto no prompt.
Ele recebe só as regras de raciocínio e duas ferramentas:

- `getCustomerProfile(customerId)` — perfil do tutor, pets, compras, sinais de navegação
- `searchProducts(species, lifeStage, category)` — busca no catálogo

O próprio modelo decide **quando e como** chamar cada uma, infere a fase de vida do pet
(filhote / adulto / sênior) a partir da idade, cruza isso com `healthNotes` e
`browsingSignals`, e só então monta as seções da tela — sempre com um campo `reason`
explicando a decisão.

Exemplo de resposta (simplificado):

```json
{
  "customerId": "cust-004",
  "generatedAt": "2026-08-22T14:30:00Z",
  "sections": [
    {
      "type": "CAROUSEL",
      "title": "Cuidado especial para as articulações do Bidu",
      "reason": "Bidu tem 9 anos e a ficha de saúde indica sensibilidade articular; o tutor também buscou por 'suplemento articulação cachorro idoso'.",
      "productIds": ["suplemento-articulacao", "cama-ortopedica"]
    }
  ]
}
```

## 🏗️ Stack

- **Kotlin** + **Spring Boot 3**
- **Spring AI** (`spring-ai-starter-model-anthropic`) com **Claude** via *tool calling* e *structured output*
- Dados de analytics/catálogo mockados em JSON (`src/main/resources/mocks`) — fácil de trocar
  por chamadas reais a um data warehouse / serviço de produtos
- **springdoc-openapi** para Swagger UI

## 📁 Estrutura

```
src/main/kotlin/com/petbff/
 ├── screen/      → Controller + orquestração da tela (com fallback se a IA falhar)
 ├── agent/       → ChatClient, prompt do sistema, tools expostas ao modelo
 ├── analytics/   → Perfil do tutor/pet (mock, simula analytics/CRM)
 ├── catalog/     → Catálogo de produtos (mock)
 └── contract/    → DTOs do "contrato de tela" (Server-Driven UI)
```

## ▶️ Como rodar

**Pré-requisitos:** JDK 21 e uma chave de API da Anthropic ([console.anthropic.com](https://console.anthropic.com)).

```bash
# 1. copie o exemplo de variáveis de ambiente
cp .env.example .env
# edite o .env com sua ANTHROPIC_API_KEY

# 2. exporte a variável (ou use um plugin do Gradle/IDE que leia .env)
export ANTHROPIC_API_KEY=sk-ant-...

# 3. rode
./gradlew bootRun
```

> Este projeto usa o wrapper padrão do Gradle. Se o `gradlew` não existir no seu clone,
> rode `gradle wrapper` uma vez (com Gradle 8+ instalado) para gerá-lo.

A API sobe em `http://localhost:8080`. Documentação interativa em `http://localhost:8080/docs`.

### Testando

```bash
# lista os clientes mockados disponíveis
curl http://localhost:8080/customers

# gera a tela personalizada de um cliente
curl http://localhost:8080/screen/cust-004 | jq
```

Experimente os 4 perfis mockados (`cust-001` a `cust-004`) — cada um gera uma tela bem
diferente: filhote recém-chegado, gato sênior, dois pets de espécies diferentes, e cão
idoso com sensibilidade articular.

## 🖥️ Front-end de demonstração

O arquivo `frontend/index.html` é um front estático (HTML/CSS/JS puro, sem build) que
renderiza a tela como um mockup de app — ótimo para print/gif de LinkedIn.

- **Funciona offline por padrão**: traz embutidos os mesmos 4 perfis mockados do backend,
  já com as seções que o agente geraria, então dá pra abrir o arquivo direto no navegador
  sem precisar rodar o Spring Boot.
- **Modo "BFF real"**: alternando para esse modo e apontando a URL (`http://localhost:8080`
  por padrão), ele chama `GET /screen/{customerId}` de verdade e renderiza a resposta do
  agente ao vivo.
- Botão **"ver JSON gerado pela IA"** expõe o JSON cru da tela — reforça visualmente o
  conceito de Server-Driven UI para quem for ver o post/repo.

```bash
open frontend/index.html   # ou apenas dê duplo clique no arquivo
```

## 🛡️ Resiliência

Se a chamada ao modelo falhar (chave ausente, rate limit, timeout), o `ScreenOrchestrator`
cai para uma tela mínima de fallback em vez de derrubar a requisição — importante para uma
demo pública não quebrar na frente de todo mundo. 😄

## 🔭 Próximos passos (fora do escopo da POC)

- Cache do resultado do agente por cliente (evitar chamar o modelo a cada refresh de tela)
- Avaliação automática das telas geradas (ex.: outro agente validando se os `productIds`
  fazem sentido para o perfil)
- Métricas de custo/latência por chamada ao modelo
- Streaming da resposta para o app renderizar seção por seção

---

Feito como POC para estudo de **Server-Driven UI + Agentes de IA com Spring AI**.
Sinta-se à vontade para abrir issues, sugerir melhorias ou usar como ponto de partida
para seu próprio projeto.

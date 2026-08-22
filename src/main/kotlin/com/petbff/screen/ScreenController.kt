package com.petbff.screen

import com.petbff.analytics.AnalyticsService
import com.petbff.contract.ScreenResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@Tag(name = "Screen", description = "Tela inicial personalizada, montada por um agente de IA")
class ScreenController(
    private val orchestrator: ScreenOrchestrator,
    private val analyticsService: AnalyticsService
) {

    @GetMapping("/screen/{customerId}")
    @Operation(summary = "Gera a tela inicial de venda personalizada para o cliente informado")
    fun getScreen(@PathVariable customerId: String): ScreenResponse =
        orchestrator.buildScreen(customerId)

    @GetMapping("/customers")
    @Operation(summary = "Lista os ids de clientes mockados disponíveis para teste")
    fun listCustomers(): List<String> = analyticsService.listCustomerIds()

    @ExceptionHandler(NoSuchElementException::class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    fun handleNotFound(ex: NoSuchElementException): Map<String, String?> =
        mapOf("error" to ex.message)
}

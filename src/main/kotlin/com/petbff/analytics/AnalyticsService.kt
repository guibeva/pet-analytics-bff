package com.petbff.analytics

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.petbff.analytics.model.CustomerProfile
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Service

/**
 * Simula um serviço de Analytics/CRM que normalmente agregaria dados de
 * eventos de app, histórico de pedidos e cadastro de pets.
 *
 * Nesta POC os dados vêm de um JSON estático em resources/mocks,
 * mas a interface foi pensada para ser substituída por uma chamada
 * HTTP/gRPC a um serviço real sem impacto no restante do fluxo.
 */
@Service
class AnalyticsService {

    private val mapper = jacksonObjectMapper()

    private val profiles: Map<String, CustomerProfile> by lazy {
        val resource = ClassPathResource("mocks/customers.json")
        val list: List<CustomerProfile> = mapper.readValue(resource.inputStream)
        list.associateBy { it.customerId }
    }

    fun getProfile(customerId: String): CustomerProfile? = profiles[customerId]

    fun listCustomerIds(): List<String> = profiles.keys.toList()
}

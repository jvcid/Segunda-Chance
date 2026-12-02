
package com.unifor.segundachance.service;

import com.mercadopago.MercadoPagoConfig;
import com.mercadopago.client.preference.PreferenceClient;
import com.mercadopago.client.preference.PreferenceItemRequest;
import com.mercadopago.client.preference.PreferenceRequest;
import com.mercadopago.resources.preference.Preference;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class MercadoPagoIntegrationTest {

    @Test
    @EnabledIfEnvironmentVariable(
            named = "MERCADOPAGO_ACCESS_TOKEN",
            matches = ".+"
    )
    void deveCriarPreferenciaDeTeste() throws Exception {

        MercadoPagoConfig.setAccessToken(
                System.getenv("MERCADOPAGO_ACCESS_TOKEN")
        );

        PreferenceItemRequest item =
                PreferenceItemRequest.builder()
                        .id("TESTE-001")
                        .title("Livro de Algoritmos - Teste")
                        .quantity(1)
                        .currencyId("BRL")
                        .unitPrice(new BigDecimal("75.00"))
                        .build();

        PreferenceRequest request =
                PreferenceRequest.builder()
                        .items(List.of(item))
                        .externalReference(
                                "TESTE-" + UUID.randomUUID()
                        )
                        .build();

        Preference preference =
                new PreferenceClient().create(request);

        assertNotNull(preference.getId());
        assertFalse(preference.getId().isBlank());

        assertNotNull(preference.getInitPoint());
        assertTrue(
                preference.getInitPoint().startsWith("https://")
        );

        System.out.println(
                "Preferencia de teste criada: "
                        + preference.getId()
        );
    }
}

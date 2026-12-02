package com.unifor.segundachance.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

@Configuration
public class MercadoPagoConfig {

    @Value("${mercadopago.access-token:}")
    private String accessToken;

    @PostConstruct
    public void inicializar() {
        if (accessToken != null && !accessToken.isBlank()) {
            com.mercadopago.MercadoPagoConfig.setAccessToken(accessToken);
        }
    }
}
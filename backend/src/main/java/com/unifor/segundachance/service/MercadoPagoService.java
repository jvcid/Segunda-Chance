
package com.unifor.segundachance.service;

import com.mercadopago.client.preference.PreferenceBackUrlsRequest;
import com.mercadopago.client.preference.PreferenceClient;
import com.mercadopago.client.preference.PreferenceItemRequest;
import com.mercadopago.client.preference.PreferenceRequest;
import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.exceptions.MPException;
import com.mercadopago.resources.preference.Preference;

import com.unifor.segundachance.entity.Pedido;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MercadoPagoService {

    private final PreferenceClient preferenceClient;

    @Value("${app.frontend-url:http://localhost:4200}")
    private String frontendUrl;

    public MercadoPagoService() {
        this.preferenceClient = new PreferenceClient();
    }

    public Preference criarPreferencia(Pedido pedido)
            throws MPException, MPApiException {

        PreferenceItemRequest item =
                PreferenceItemRequest.builder()
                        .id(pedido.getAnuncio().getId().toString())
                        .title(pedido.getAnuncio().getTitulo())
                        .quantity(1)
                        .currencyId("BRL")
                        .unitPrice(pedido.getValorTotal())
                        .build();

        PreferenceRequest request =
                PreferenceRequest.builder()
                        .items(List.of(item))
                        .backUrls(PreferenceBackUrlsRequest.builder()
                                .success(frontendUrl + "/pedidos/" + pedido.getId())
                                .failure(frontendUrl + "/pedidos/" + pedido.getId())
                                .pending(frontendUrl + "/pedidos/" + pedido.getId())
                                .build())
                        .autoReturn("approved")
                        .externalReference(
                                pedido.getId().toString()
                        )
                        .build();

        return preferenceClient.create(request);
    }

    public Preference consultarPreferencia(String preferenceId)
            throws MPException, MPApiException {

        if (preferenceId == null || preferenceId.isBlank()) {
            throw new IllegalArgumentException(
                    "Identificador de preferência inválido"
            );
        }

        return preferenceClient.get(preferenceId);
    }

}

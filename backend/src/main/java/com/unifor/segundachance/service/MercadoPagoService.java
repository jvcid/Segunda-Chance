
package com.unifor.segundachance.service;

import com.mercadopago.client.preference.PreferenceClient;
import com.mercadopago.client.preference.PreferenceItemRequest;
import com.mercadopago.client.preference.PreferenceRequest;
import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.exceptions.MPException;
import com.mercadopago.resources.preference.Preference;

import com.unifor.segundachance.entity.Pedido;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MercadoPagoService {

    private final PreferenceClient preferenceClient;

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
                        .externalReference(
                                pedido.getId().toString()
                        )
                        .build();

        return preferenceClient.create(request);
    }
}

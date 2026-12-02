
package com.unifor.segundachance.controller;

import com.mercadopago.exceptions.MPInvalidWebhookSignatureException;
import com.mercadopago.webhook.WebhookSignatureValidator;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhooks/mercadopago")
public class MercadoPagoWebhookController {

    @Value("${mercadopago.webhook-secret:}")
    private String webhookSecret;

    @PostMapping
    public ResponseEntity<Void> receber(
            @RequestHeader(
                    value = "x-signature",
                    required = false
            ) String signature,

            @RequestHeader(
                    value = "x-request-id",
                    required = false
            ) String requestId,

            @RequestParam(
                    name = "data.id",
                    required = false
            ) String dataId,

            @RequestParam(
                    name = "type",
                    required = false
            ) String type
    ) {
        if (webhookSecret == null
                || webhookSecret.isBlank()
                || signature == null
                || requestId == null
                || dataId == null) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .build();
        }

        try {
            WebhookSignatureValidator.validate(
                    signature,
                    requestId,
                    dataId,
                    webhookSecret
            );
        } catch (MPInvalidWebhookSignatureException ex) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .build();
        }

        if (!"payment".equals(type)) {
            return ResponseEntity.ok().build();
        }

        // Próxima etapa:
        // consultar o pagamento e atualizar o pedido.

        return ResponseEntity.ok().build();
    }
}

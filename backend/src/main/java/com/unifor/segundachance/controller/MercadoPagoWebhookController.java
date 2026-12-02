package com.unifor.segundachance.controller;

import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.exceptions.MPException;
import com.mercadopago.exceptions.MPInvalidWebhookSignatureException;
import com.mercadopago.webhook.WebhookSignatureValidator;
import com.unifor.segundachance.exception.BusinessException;
import com.unifor.segundachance.service.PagamentoConciliacaoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhooks/mercadopago")
public class MercadoPagoWebhookController {

    private static final Logger log = LoggerFactory.getLogger(MercadoPagoWebhookController.class);
    private final PagamentoConciliacaoService conciliacaoService;

    @Value("${mercadopago.webhook-secret:}")
    private String webhookSecret;

    public MercadoPagoWebhookController(PagamentoConciliacaoService conciliacaoService) {
        this.conciliacaoService = conciliacaoService;
    }

    @PostMapping
    public ResponseEntity<Void> receber(
            @RequestHeader(value = "x-signature", required = false) String signature,
            @RequestHeader(value = "x-request-id", required = false) String requestId,
            @RequestParam(name = "data.id", required = false) String dataId,
            @RequestParam(name = "type", required = false) String type
    ) {
        if (webhookSecret == null || webhookSecret.isBlank()
                || signature == null || signature.isBlank()
                || requestId == null || requestId.isBlank()
                || dataId == null || dataId.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        try {
            WebhookSignatureValidator.validate(signature, requestId, dataId, webhookSecret);
        } catch (MPInvalidWebhookSignatureException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (!"payment".equals(type)) {
            return ResponseEntity.ok().build();
        }

        final long pagamentoId;
        try {
            pagamentoId = Long.parseLong(dataId);
            if (pagamentoId <= 0) {
                return ResponseEntity.badRequest().build();
            }
        } catch (NumberFormatException ex) {
            return ResponseEntity.badRequest().build();
        }

        try {
            conciliacaoService.conciliar(pagamentoId);
            return ResponseEntity.ok().build();
        } catch (BusinessException ex) {
            // Não confirmar recebimento como processado: é preciso reconciliar
            // manualmente pagamentos aprovados com dados divergentes ou reserva vencida.
            log.warn("Pagamento {} exige reconciliação: {}", pagamentoId, ex.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (MPApiException | MPException ex) {
            log.error("Falha ao consultar pagamento {} no Mercado Pago", pagamentoId, ex);
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).build();
        }
    }
}

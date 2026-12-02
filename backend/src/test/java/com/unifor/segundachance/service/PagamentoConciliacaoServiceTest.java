package com.unifor.segundachance.service;

import com.unifor.segundachance.dto.response.PagamentoConsultadoDTO;
import com.unifor.segundachance.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PagamentoConciliacaoServiceTest {
    @Mock PagamentoConsultaService consultaService;
    @Mock PagamentoConfirmacaoService confirmacaoService;
    @InjectMocks PagamentoConciliacaoService service;

    private PagamentoConsultadoDTO pagamento(String referencia, String status) {
        return new PagamentoConsultadoDTO(123L, referencia, status,
                new BigDecimal("75.00"), "BRL");
    }

    @Test
    void aprovadoDeveConfirmarPedido() throws Exception {
        PagamentoConsultadoDTO p = pagamento("50", "approved");
        when(consultaService.consultar(123L)).thenReturn(p);
        service.conciliar(123L);
        verify(confirmacaoService).confirmar(50, p);
    }

    @Test
    void pendenteNaoDeveConfirmarPedido() throws Exception {
        when(consultaService.consultar(123L)).thenReturn(pagamento("50", "pending"));
        service.conciliar(123L);
        verifyNoInteractions(confirmacaoService);
    }

    @Test
    void referenciaInvalidaNaoDeveConfirmar() throws Exception {
        when(consultaService.consultar(123L)).thenReturn(pagamento("pedido-50", "approved"));
        assertThrows(BusinessException.class, () -> service.conciliar(123L));
        verifyNoInteractions(confirmacaoService);
    }

    @Test
    void idInvalidoNaoDeveConsultarProvedor() {
        assertThrows(IllegalArgumentException.class, () -> service.conciliar(0L));
        verifyNoInteractions(consultaService, confirmacaoService);
    }
}

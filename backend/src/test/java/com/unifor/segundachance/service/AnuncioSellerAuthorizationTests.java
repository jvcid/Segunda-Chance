package com.unifor.segundachance.service;

import com.unifor.segundachance.dto.request.AnuncioRequestDTO;
import com.unifor.segundachance.entity.User;
import com.unifor.segundachance.entity.enums.TipoAnuncio;
import com.unifor.segundachance.exception.ForbiddenOperationException;
import com.unifor.segundachance.repository.AnuncioRepository;
import com.unifor.segundachance.repository.CategoryRepository;
import com.unifor.segundachance.repository.ImagemAnuncioRepository;
import com.unifor.segundachance.repository.SellerProfileRepository;
import com.unifor.segundachance.security.AuthenticatedUserService;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class AnuncioSellerAuthorizationTests {
    @Test
    void buyerWithoutSellerProfileCannotPublish() {
        AnuncioRepository anuncios = mock(AnuncioRepository.class);
        CategoryRepository categories = mock(CategoryRepository.class);
        AuthenticatedUserService current = mock(AuthenticatedUserService.class);
        ImagemAnuncioRepository imagens = mock(ImagemAnuncioRepository.class);
        SellerProfileRepository sellers = mock(SellerProfileRepository.class);
        User buyer = new User();
        buyer.setId(42);
        when(current.getAuthenticatedUser()).thenReturn(buyer);
        when(sellers.existsByUserId(42)).thenReturn(false);
        // Category is looked up before authorization in existing flow.
        when(categories.findById(1)).thenReturn(java.util.Optional.of(new com.unifor.segundachance.entity.Category()));
        AnuncioService service = new AnuncioService(anuncios, categories, current, imagens, sellers);
        AnuncioRequestDTO request = new AnuncioRequestDTO();
        request.setTitulo("Produto de teste");
        request.setDescricao("Descrição de teste válida");
        request.setTipo(TipoAnuncio.VENDA);
        request.setPreco(new BigDecimal("50.00"));
        request.setCategoryId(1);
        assertThrows(ForbiddenOperationException.class, () -> service.create(request));
        verify(anuncios, never()).save(any());
    }
}

package com.unifor.segundachance.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SellerActivationRequestDTO(
        @NotBlank(message = "Nome da loja é obrigatório")
        @Size(min = 3, max = 100, message = "Nome da loja deve ter entre 3 e 100 caracteres")
        String storeName
) {}

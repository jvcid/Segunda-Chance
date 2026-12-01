package com.unifor.segundachance.dto.response;

public record AccountIdentityResponseDTO(
        Integer userId,
        String buyerId,
        String sellerId,
        String storeName
) {}

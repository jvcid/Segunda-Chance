package com.unifor.segundachance.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AccountIdFormatTests {
    @Test
    void usesSeparateReadableBuyerAndSellerPrefixes() {
        assertEquals("B-000001", AccountService.formatId("B", 1L));
        assertEquals("S-000001", AccountService.formatId("S", 1L));
        assertEquals("B-1000000", AccountService.formatId("B", 1000000L));
    }
}

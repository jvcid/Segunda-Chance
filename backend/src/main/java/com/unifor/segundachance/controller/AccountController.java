package com.unifor.segundachance.controller;

import com.unifor.segundachance.dto.request.SellerActivationRequestDTO;
import com.unifor.segundachance.dto.response.AccountIdentityResponseDTO;
import com.unifor.segundachance.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/account")
public class AccountController {
    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/me")
    public AccountIdentityResponseDTO me() { return accountService.me(); }

    @PostMapping("/seller")
    public AccountIdentityResponseDTO activateSeller(
            @Valid @RequestBody SellerActivationRequestDTO request) {
        return accountService.activateSeller(request.storeName());
    }
}

package com.unifor.segundachance.service;

import com.unifor.segundachance.dto.response.AccountIdentityResponseDTO;
import com.unifor.segundachance.entity.BuyerProfile;
import com.unifor.segundachance.entity.SellerProfile;
import com.unifor.segundachance.entity.User;
import com.unifor.segundachance.repository.BuyerProfileRepository;
import com.unifor.segundachance.repository.SellerProfileRepository;
import com.unifor.segundachance.security.AuthenticatedUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;

@Service
public class AccountService {
    private final BuyerProfileRepository buyers;
    private final SellerProfileRepository sellers;
    private final AuthenticatedUserService authenticatedUser;

    public AccountService(BuyerProfileRepository buyers,
                          SellerProfileRepository sellers,
                          AuthenticatedUserService authenticatedUser) {
        this.buyers = buyers;
        this.sellers = sellers;
        this.authenticatedUser = authenticatedUser;
    }

    /** Cadastro inicial. Deve ser chamado dentro da mesma transação de criação de usuário. */
    @Transactional
    public void registerBuyer(User user) {
        if (buyers.findByUserId(user.getId()).isEmpty()) {
            buyers.saveAndFlush(new BuyerProfile(user));
        }
    }

    @Transactional
    public AccountIdentityResponseDTO me() {
        User user = authenticatedUser.getAuthenticatedUser();
        BuyerProfile buyer = ensureBuyer(user);
        SellerProfile seller = sellers.findByUserId(user.getId()).orElse(null);
        return response(user, buyer, seller);
    }

    @Transactional
    public AccountIdentityResponseDTO activateSeller(String storeName) {
        User user = authenticatedUser.getAuthenticatedUser();
        BuyerProfile buyer = ensureBuyer(user);
        SellerProfile seller = sellers.findByUserId(user.getId()).orElse(null);
        if (seller == null) {
            seller = sellers.saveAndFlush(new SellerProfile(user, storeName.trim()));
        }
        return response(user, buyer, seller);
    }

    private BuyerProfile ensureBuyer(User user) {
        return buyers.findByUserId(user.getId())
                .orElseGet(() -> buyers.saveAndFlush(new BuyerProfile(user)));
    }

    private AccountIdentityResponseDTO response(User user, BuyerProfile buyer, SellerProfile seller) {
        return new AccountIdentityResponseDTO(
                user.getId(),
                formatId("B", buyer.getId()),
                seller == null ? null : formatId("S", seller.getId()),
                seller == null ? null : seller.getStoreName()
        );
    }

    public static String formatId(String prefix, Long numericId) {
        return String.format(Locale.ROOT, "%s-%06d", prefix, numericId);
    }
}

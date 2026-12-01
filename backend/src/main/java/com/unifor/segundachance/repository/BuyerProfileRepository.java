package com.unifor.segundachance.repository;

import com.unifor.segundachance.entity.BuyerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface BuyerProfileRepository extends JpaRepository<BuyerProfile, Long> {
    Optional<BuyerProfile> findByUserId(Integer userId);
}

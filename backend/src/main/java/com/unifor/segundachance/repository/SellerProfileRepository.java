package com.unifor.segundachance.repository;

import com.unifor.segundachance.entity.SellerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SellerProfileRepository extends JpaRepository<SellerProfile, Long> {
    Optional<SellerProfile> findByUserId(Integer userId);
    boolean existsByUserId(Integer userId);
}

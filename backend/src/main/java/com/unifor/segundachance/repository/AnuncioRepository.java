package com.unifor.segundachance.repository;

import com.unifor.segundachance.entity.Anuncio;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface AnuncioRepository
        extends JpaRepository<Anuncio, Integer>,
        JpaSpecificationExecutor<Anuncio> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Anuncio> findWithLockById(Integer id);

    List<Anuncio> findByUserIdOrderByCreatedAtDesc(Integer userId);
}

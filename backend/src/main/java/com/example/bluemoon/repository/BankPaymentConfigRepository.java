package com.example.bluemoon.repository;

import com.example.bluemoon.model.BankPaymentConfig;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BankPaymentConfigRepository extends JpaRepository<BankPaymentConfig, Long> {

    @EntityGraph(attributePaths = "updatedBy")
    Optional<BankPaymentConfig> findFirstByActiveTrueOrderByIdDesc();
}

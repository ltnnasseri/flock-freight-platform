package com.flockfreight.platform.repository;

import com.flockfreight.platform.domain.Shipper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ShipperRepository extends JpaRepository<Shipper, UUID> {

    Optional<Shipper> findByCompanyCode(String companyCode);

    Optional<Shipper> findByEmail(String email);

    boolean existsByCompanyCode(String companyCode);
}

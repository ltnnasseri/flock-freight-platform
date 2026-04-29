package com.flockfreight.platform.repository;

import com.flockfreight.platform.domain.Carrier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CarrierRepository extends JpaRepository<Carrier, UUID> {

    Optional<Carrier> findByMcNumber(String mcNumber);

    List<Carrier> findByAvailableTrue();
}

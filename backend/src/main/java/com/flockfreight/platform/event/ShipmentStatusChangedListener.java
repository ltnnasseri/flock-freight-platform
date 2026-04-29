package com.flockfreight.platform.event;

import com.flockfreight.platform.domain.ShipmentStatusHistory;
import com.flockfreight.platform.repository.ShipmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Listens for ShipmentStatusChangedEvent and persists an audit trail entry.
 * Running @Async keeps the audit write off the critical path.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ShipmentStatusChangedListener {

    private final ShipmentRepository shipmentRepository;

    @EventListener
    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onStatusChanged(ShipmentStatusChangedEvent event) {
        log.info("Shipment {} transitioned {} → {}",
                event.getShipmentId(), event.getPreviousStatus(), event.getNewStatus());

        shipmentRepository.findById(event.getShipmentId()).ifPresent(shipment -> {
            // In a production system, persist to shipment_status_history table
            // via a dedicated StatusHistoryRepository. Shown here as log for brevity.
            log.debug("Audit: shipment={} prev={} new={} by={}",
                    event.getShipmentId(),
                    event.getPreviousStatus(),
                    event.getNewStatus(),
                    event.getChangedBy());
        });
    }
}

package br.com.edson.purchaseflowapi.repository;

import br.com.edson.purchaseflowapi.entity.PurchaseRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseRequestRepository
        extends JpaRepository<PurchaseRequest, Long> {

}

package br.com.edson.purchaseflowapi.service;

import br.com.edson.purchaseflowapi.approval.handler.ApprovalHandler;
import br.com.edson.purchaseflowapi.approval.handler.ApprovalResult;
import br.com.edson.purchaseflowapi.dto.CreatePurchaseRequestDTO;
import br.com.edson.purchaseflowapi.dto.PurchaseRequestResponseDTO;
import br.com.edson.purchaseflowapi.entity.PurchaseRequest;
import br.com.edson.purchaseflowapi.entity.PurchaseStatus;
import br.com.edson.purchaseflowapi.exception.PurchaseRequestNotFoundException;
import br.com.edson.purchaseflowapi.repository.PurchaseRequestRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PurchaseRequestService {

    private final PurchaseRequestRepository repository;
    private final ApprovalHandler approvalChain;

    public PurchaseRequestService(PurchaseRequestRepository repository, ApprovalHandler approvalChain) {
        this.repository = repository;
        this.approvalChain = approvalChain;
    }

    public PurchaseRequestResponseDTO create(CreatePurchaseRequestDTO dto) {
        PurchaseRequest request = new PurchaseRequest();

        request.setRequesterName(dto.getRequesterName());
        request.setDescription(dto.getDescription());
        request.setAmount(dto.getAmount());

        ApprovalResult approvalResult = approvalChain.handle(request);
        request.setStatus(mapToStatus(approvalResult));

        PurchaseRequest savedRequest = repository.save(request);

        return toResponseDTO(savedRequest);
    }

    public List<PurchaseRequestResponseDTO> findAll() {
        return repository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public PurchaseRequestResponseDTO findById(Long id) {
        return toResponseDTO(repository.findById(id)
                .orElseThrow(() -> new PurchaseRequestNotFoundException("Solicitação de compra não encontrada com ID " + id)));
    }

    private PurchaseStatus mapToStatus(ApprovalResult result) {
        if (result == null) {
            return PurchaseStatus.PENDING;
        }
        return switch (result) {
            case APPROVED -> PurchaseStatus.APPROVED;
            case REJECTED -> PurchaseStatus.REJECTED;
            case PENDING, NO_AUTHORITY -> PurchaseStatus.PENDING;
        };
    }

    private PurchaseRequestResponseDTO toResponseDTO(PurchaseRequest request) {
        return new PurchaseRequestResponseDTO(
                request.getId(),
                request.getRequesterName(),
                request.getDescription(),
                request.getAmount(),
                request.getStatus().name(),
                request.getCreatedAt()
        );
    }
}

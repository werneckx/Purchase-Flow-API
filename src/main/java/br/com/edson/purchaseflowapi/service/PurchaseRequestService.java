package br.com.edson.purchaseflowapi.service;
import br.com.edson.purchaseflowapi.dto.CreatePurchaseRequestDTO;

import br.com.edson.purchaseflowapi.dto.PurchaseRequestResponseDTO;
import br.com.edson.purchaseflowapi.entity.PurchaseRequest;
import br.com.edson.purchaseflowapi.exception.PurchaseRequestNotFoundException;
import br.com.edson.purchaseflowapi.repository.PurchaseRequestRepository;
import jakarta.persistence.Id;
import org.springframework.stereotype.Service;

import java.util.List;

import java.util.Optional;

@Service
public class PurchaseRequestService {

    private final PurchaseRequestRepository repository;
    public PurchaseRequestService(PurchaseRequestRepository repository) {
        this.repository = repository;
    }

    public PurchaseRequestResponseDTO create(CreatePurchaseRequestDTO dto) {
        PurchaseRequest request = new PurchaseRequest();

        request.setRequesterName(dto.getRequesterName());
        request.setDescription(dto.getDescription());
        request.setAmount(dto.getAmount());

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
        return toResponseDTO(repository.findById(id).orElseThrow(() -> new PurchaseRequestNotFoundException("Solicitação de compra não encontrada com ID " + id)));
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

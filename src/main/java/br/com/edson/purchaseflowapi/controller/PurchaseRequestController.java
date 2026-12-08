package br.com.edson.purchaseflowapi.controller;


import br.com.edson.purchaseflowapi.dto.CreatePurchaseRequestDTO;
import br.com.edson.purchaseflowapi.dto.PurchaseRequestResponseDTO;
import br.com.edson.purchaseflowapi.entity.PurchaseRequest;
import br.com.edson.purchaseflowapi.service.PurchaseRequestService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/purchase-requests")
public class PurchaseRequestController {

    private final PurchaseRequestService service;

    public PurchaseRequestController(PurchaseRequestService service) {
        this.service = service;
    }

    @PostMapping
    public PurchaseRequestResponseDTO create(@Valid @RequestBody CreatePurchaseRequestDTO dto) {
        return service.create(dto);
    }

    @GetMapping
    public List<PurchaseRequestResponseDTO> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public PurchaseRequestResponseDTO findById(@PathVariable Long id) {
        return service.findById(id);
    }

}



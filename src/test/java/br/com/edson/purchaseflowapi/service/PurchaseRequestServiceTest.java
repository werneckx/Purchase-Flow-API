package br.com.edson.purchaseflowapi.service;

import br.com.edson.purchaseflowapi.dto.CreatePurchaseRequestDTO;
import br.com.edson.purchaseflowapi.dto.PurchaseRequestResponseDTO;
import br.com.edson.purchaseflowapi.entity.PurchaseRequest;
import br.com.edson.purchaseflowapi.exception.PurchaseRequestNotFoundException;
import br.com.edson.purchaseflowapi.repository.PurchaseRequestRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)

public
class PurchaseRequestServiceTest {

    @Mock
    private PurchaseRequestRepository repository;

    @InjectMocks
    private PurchaseRequestService service;

    @Test
    void shouldReturnPurchaseRequests() {
        PurchaseRequest pR1 = new PurchaseRequest();
        PurchaseRequest pR2 = new PurchaseRequest();

        List<PurchaseRequest> purchaseRequestList =
                List.of(
                        pR1,
                        pR2
                );

        when(repository.findAll()).thenReturn(purchaseRequestList);

        List<PurchaseRequestResponseDTO> findAllPurchaseRequests = service.findAll();

        assertEquals(purchaseRequestList.size(), findAllPurchaseRequests.size());
        assertEquals("PENDING", findAllPurchaseRequests.get(0).getStatus());
        verify(repository, times(1)).findAll();
    }

    @Test
    void shouldCreatePurchaseRequest() {
        CreatePurchaseRequestDTO createPurchaseRequestDTO = new CreatePurchaseRequestDTO();
        createPurchaseRequestDTO.setRequesterName("Edson Rodrigues");
        createPurchaseRequestDTO.setDescription("Compra de Notebook");
        createPurchaseRequestDTO.setAmount(BigDecimal.valueOf(3500.00));

        when(repository.save(any(PurchaseRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PurchaseRequestResponseDTO result = service.create(createPurchaseRequestDTO);

        assertEquals("Edson Rodrigues", result.getRequesterName());
        assertEquals("Compra de Notebook", result.getDescription());
        assertEquals(BigDecimal.valueOf(3500.00), result.getAmount());

        verify(repository, times(1)).save(any(PurchaseRequest.class));
    }

    @Test
    void shouldReturnPurchaseRequestById() {
        PurchaseRequest purchaseRequest = new PurchaseRequest();
        purchaseRequest.setId(1L);

        when(repository.findById(1L)).thenReturn(Optional.of(purchaseRequest));

        PurchaseRequestResponseDTO result = service.findById(purchaseRequest.getId());
        assertEquals(1L, result.getId());
        assertEquals("PENDING", result.getStatus());
    }

    @Test
    void shouldReturnPurchaseRequestByIdNotFound() {
        PurchaseRequest purchaseRequest = new PurchaseRequest();
        purchaseRequest.setId(99L);

        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(PurchaseRequestNotFoundException.class, () -> service.findById(purchaseRequest.getId()));
    }


}

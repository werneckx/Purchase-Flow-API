package br.com.edson.purchaseflowapi.service;

import br.com.edson.purchaseflowapi.approval.handler.ApprovalHandler;
import br.com.edson.purchaseflowapi.approval.handler.ApprovalResult;
import br.com.edson.purchaseflowapi.dto.CreatePurchaseRequestDTO;
import br.com.edson.purchaseflowapi.dto.PurchaseRequestResponseDTO;
import br.com.edson.purchaseflowapi.entity.PurchaseRequest;
import br.com.edson.purchaseflowapi.entity.PurchaseStatus;
import br.com.edson.purchaseflowapi.exception.PurchaseRequestNotFoundException;
import br.com.edson.purchaseflowapi.repository.PurchaseRequestRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PurchaseRequestServiceTest {

    @Mock
    private PurchaseRequestRepository repository;

    @Mock
    private ApprovalHandler approvalChain;

    @InjectMocks
    private PurchaseRequestService service;

    @Test
    void shouldReturnPurchaseRequests() {
        PurchaseRequest pR1 = new PurchaseRequest();
        PurchaseRequest pR2 = new PurchaseRequest();

        List<PurchaseRequest> purchaseRequestList = List.of(pR1, pR2);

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

        when(approvalChain.handle(any(PurchaseRequest.class))).thenReturn(ApprovalResult.APPROVED);
        when(repository.save(any(PurchaseRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PurchaseRequestResponseDTO result = service.create(createPurchaseRequestDTO);

        assertEquals("Edson Rodrigues", result.getRequesterName());
        assertEquals("Compra de Notebook", result.getDescription());
        assertEquals(BigDecimal.valueOf(3500.00), result.getAmount());
        assertEquals("APPROVED", result.getStatus());

        verify(approvalChain, times(1)).handle(any(PurchaseRequest.class));
        verify(repository, times(1)).save(any(PurchaseRequest.class));
    }

    @Test
    void shouldPersistRejectedStatusWhenApprovalChainRejects() {
        CreatePurchaseRequestDTO dto = new CreatePurchaseRequestDTO();
        dto.setRequesterName("Edson Rodrigues");
        dto.setDescription("Compra rejeitada");
        dto.setAmount(new BigDecimal("60000.00"));

        when(approvalChain.handle(any(PurchaseRequest.class))).thenReturn(ApprovalResult.REJECTED);
        when(repository.save(any(PurchaseRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PurchaseRequestResponseDTO result = service.create(dto);

        ArgumentCaptor<PurchaseRequest> captor = ArgumentCaptor.forClass(PurchaseRequest.class);
        verify(repository).save(captor.capture());
        assertEquals(PurchaseStatus.REJECTED, captor.getValue().getStatus());
        assertEquals("REJECTED", result.getStatus());
    }

    @Test
    void shouldKeepPendingStatusWhenApprovalChainReturnsNoAuthority() {
        CreatePurchaseRequestDTO dto = new CreatePurchaseRequestDTO();
        dto.setRequesterName("Edson Rodrigues");
        dto.setDescription("Compra sem alçada");
        dto.setAmount(new BigDecimal("5000.00"));

        when(approvalChain.handle(any(PurchaseRequest.class))).thenReturn(ApprovalResult.NO_AUTHORITY);
        when(repository.save(any(PurchaseRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PurchaseRequestResponseDTO result = service.create(dto);

        ArgumentCaptor<PurchaseRequest> captor = ArgumentCaptor.forClass(PurchaseRequest.class);
        verify(repository).save(captor.capture());
        assertEquals(PurchaseStatus.PENDING, captor.getValue().getStatus());
        assertEquals("PENDING", result.getStatus());
    }

    @Test
    void shouldPersistPendingStatusWhenApprovalChainReturnsPending() {
        CreatePurchaseRequestDTO dto = new CreatePurchaseRequestDTO();
        dto.setRequesterName("Edson Rodrigues");
        dto.setDescription("Compra pendente");
        dto.setAmount(new BigDecimal("15000.00"));

        when(approvalChain.handle(any(PurchaseRequest.class))).thenReturn(ApprovalResult.PENDING);
        when(repository.save(any(PurchaseRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PurchaseRequestResponseDTO result = service.create(dto);

        ArgumentCaptor<PurchaseRequest> captor = ArgumentCaptor.forClass(PurchaseRequest.class);
        verify(repository).save(captor.capture());
        assertEquals(PurchaseStatus.PENDING, captor.getValue().getStatus());
        assertEquals("PENDING", result.getStatus());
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

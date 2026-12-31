package br.com.edson.purchaseflowapi.approval.handler;

import br.com.edson.purchaseflowapi.approval.ApprovalChainConfig;
import br.com.edson.purchaseflowapi.approval.strategy.CEOApprovalStrategy;
import br.com.edson.purchaseflowapi.approval.strategy.DirectorApprovalStrategy;
import br.com.edson.purchaseflowapi.approval.strategy.ManagerApprovalStrategy;
import br.com.edson.purchaseflowapi.approval.strategy.SupervisorApprovalStrategy;
import br.com.edson.purchaseflowapi.entity.PurchaseRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApprovalFlowTest {

    private SupervisorApprovalHandler supervisor;
    private ManagerApprovalHandler manager;
    private DirectorApprovalHandler director;
    private CEOApprovalHandler ceo;

    @BeforeEach
    void setUp() {
        supervisor = spy(new SupervisorApprovalHandler(new SupervisorApprovalStrategy()));
        manager = spy(new ManagerApprovalHandler(new ManagerApprovalStrategy()));
        director = spy(new DirectorApprovalHandler(new DirectorApprovalStrategy()));
        ceo = spy(new CEOApprovalHandler(new CEOApprovalStrategy()));

        supervisor.setNext(manager);
        manager.setNext(director);
        director.setNext(ceo);
    }

    private PurchaseRequest createRequest(String amount) {
        PurchaseRequest request = new PurchaseRequest();
        request.setRequesterName("Edson Rodrigues");
        request.setDescription("Solicitação de teste");
        request.setAmount(new BigDecimal(amount));
        return request;
    }

    @Test
    void shouldApprove800OnlyWithSupervisor() {
        PurchaseRequest request = createRequest("800.00");

        ApprovalResult result = supervisor.handle(request);

        assertEquals(ApprovalResult.APPROVED, result);
        verify(supervisor).executeApproval(request);
        verify(manager, never()).handle(any());
        verify(director, never()).handle(any());
        verify(ceo, never()).handle(any());
    }

    @Test
    void shouldApprove1000OnlyWithSupervisor() {
        PurchaseRequest request = createRequest("1000.00");

        ApprovalResult result = supervisor.handle(request);

        assertEquals(ApprovalResult.APPROVED, result);
        verify(supervisor).executeApproval(request);
        verify(manager, never()).handle(any());
        verify(director, never()).handle(any());
        verify(ceo, never()).handle(any());
    }

    @Test
    void shouldApprove1000Point01WithSupervisorAndManager() {
        PurchaseRequest request = createRequest("1000.01");

        ApprovalResult result = supervisor.handle(request);

        assertEquals(ApprovalResult.APPROVED, result);
        InOrder inOrder = inOrder(supervisor, manager);
        inOrder.verify(supervisor).executeApproval(request);
        inOrder.verify(manager).executeApproval(request);
        verify(director, never()).handle(any());
        verify(ceo, never()).handle(any());
    }

    @Test
    void shouldApprove10000WithSupervisorAndManager() {
        PurchaseRequest request = createRequest("10000.00");

        ApprovalResult result = supervisor.handle(request);

        assertEquals(ApprovalResult.APPROVED, result);
        InOrder inOrder = inOrder(supervisor, manager);
        inOrder.verify(supervisor).executeApproval(request);
        inOrder.verify(manager).executeApproval(request);
        verify(director, never()).handle(any());
        verify(ceo, never()).handle(any());
    }

    @Test
    void shouldApprove10000Point01WithSupervisorManagerAndDirector() {
        PurchaseRequest request = createRequest("10000.01");

        ApprovalResult result = supervisor.handle(request);

        assertEquals(ApprovalResult.APPROVED, result);
        InOrder inOrder = inOrder(supervisor, manager, director);
        inOrder.verify(supervisor).executeApproval(request);
        inOrder.verify(manager).executeApproval(request);
        inOrder.verify(director).executeApproval(request);
        verify(ceo, never()).handle(any());
    }

    @Test
    void shouldApprove50000WithSupervisorManagerAndDirector() {
        PurchaseRequest request = createRequest("50000.00");

        ApprovalResult result = supervisor.handle(request);

        assertEquals(ApprovalResult.APPROVED, result);
        InOrder inOrder = inOrder(supervisor, manager, director);
        inOrder.verify(supervisor).executeApproval(request);
        inOrder.verify(manager).executeApproval(request);
        inOrder.verify(director).executeApproval(request);
        verify(ceo, never()).handle(any());
    }

    @Test
    void shouldApprove50000Point01WithAllFourApprovers() {
        PurchaseRequest request = createRequest("50000.01");

        ApprovalResult result = supervisor.handle(request);

        assertEquals(ApprovalResult.APPROVED, result);
        InOrder inOrder = inOrder(supervisor, manager, director, ceo);
        inOrder.verify(supervisor).executeApproval(request);
        inOrder.verify(manager).executeApproval(request);
        inOrder.verify(director).executeApproval(request);
        inOrder.verify(ceo).executeApproval(request);
    }

    @Test
    void shouldStopFlowWhenSupervisorRejects() {
        PurchaseRequest request = createRequest("50000.01");
        doReturn(ApprovalResult.REJECTED).when(supervisor).executeApproval(request);

        ApprovalResult result = supervisor.handle(request);

        assertEquals(ApprovalResult.REJECTED, result);
        verify(supervisor).executeApproval(request);
        verify(manager, never()).handle(any());
        verify(director, never()).handle(any());
        verify(ceo, never()).handle(any());
    }

    @Test
    void shouldStopFlowWhenManagerRejects() {
        PurchaseRequest request = createRequest("50000.01");
        doReturn(ApprovalResult.REJECTED).when(manager).executeApproval(request);

        ApprovalResult result = supervisor.handle(request);

        assertEquals(ApprovalResult.REJECTED, result);
        verify(supervisor).executeApproval(request);
        verify(manager).executeApproval(request);
        verify(director, never()).handle(any());
        verify(ceo, never()).handle(any());
    }

    @Test
    void shouldStopFlowWhenDirectorRejects() {
        PurchaseRequest request = createRequest("50000.01");
        doReturn(ApprovalResult.REJECTED).when(director).executeApproval(request);

        ApprovalResult result = supervisor.handle(request);

        assertEquals(ApprovalResult.REJECTED, result);
        verify(supervisor).executeApproval(request);
        verify(manager).executeApproval(request);
        verify(director).executeApproval(request);
        verify(ceo, never()).handle(any());
    }

    @Test
    void shouldNotApproveWhenCEORejects() {
        PurchaseRequest request = createRequest("50000.01");
        doReturn(ApprovalResult.REJECTED).when(ceo).executeApproval(request);

        ApprovalResult result = supervisor.handle(request);

        assertEquals(ApprovalResult.REJECTED, result);
        InOrder inOrder = inOrder(supervisor, manager, director, ceo);
        inOrder.verify(supervisor).executeApproval(request);
        inOrder.verify(manager).executeApproval(request);
        inOrder.verify(director).executeApproval(request);
        inOrder.verify(ceo).executeApproval(request);
    }

    @Test
    void shouldReturnNoAuthorityWhenChainEndsWithoutAuthority() {
        SupervisorApprovalHandler isolatedSupervisor =
                new SupervisorApprovalHandler(new SupervisorApprovalStrategy());
        PurchaseRequest request = createRequest("5000.00");

        ApprovalResult result = isolatedSupervisor.handle(request);

        assertEquals(ApprovalResult.NO_AUTHORITY, result);
    }

    @Test
    void shouldReturnPendingWhenApproverLeavesRequestPending() {
        PurchaseRequest request = createRequest("50000.01");
        doReturn(ApprovalResult.PENDING).when(manager).executeApproval(request);

        ApprovalResult result = supervisor.handle(request);

        assertEquals(ApprovalResult.PENDING, result);
        verify(supervisor).executeApproval(request);
        verify(manager).executeApproval(request);
        verify(director, never()).handle(any());
        verify(ceo, never()).handle(any());
    }

    @Test
    void shouldReturnRejectedWhenRequestOrAmountIsNull() {
        assertEquals(ApprovalResult.REJECTED, supervisor.handle(null));
        assertEquals(ApprovalResult.REJECTED, supervisor.handle(new PurchaseRequest()));
    }

    @Test
    void shouldNotApproveWhenStartingAtNonRequiredHandlerWithoutNext() {
        CEOApprovalHandler isolatedCeo = new CEOApprovalHandler(new CEOApprovalStrategy());
        PurchaseRequest request = createRequest("800.00");

        assertEquals(ApprovalResult.NO_AUTHORITY, isolatedCeo.handle(request));
    }

    @Test
    void shouldCreateWorkingChainFromConfig() {
        ApprovalChainConfig config = new ApprovalChainConfig();
        ApprovalHandler chain = config.createChain();

        assertEquals(ApprovalResult.APPROVED, chain.handle(createRequest("800.00")));
        assertEquals(ApprovalResult.APPROVED, chain.handle(createRequest("1000.00")));
        assertEquals(ApprovalResult.APPROVED, chain.handle(createRequest("1000.01")));
        assertEquals(ApprovalResult.APPROVED, chain.handle(createRequest("10000.00")));
        assertEquals(ApprovalResult.APPROVED, chain.handle(createRequest("10000.01")));
        assertEquals(ApprovalResult.APPROVED, chain.handle(createRequest("50000.00")));
        assertEquals(ApprovalResult.APPROVED, chain.handle(createRequest("50000.01")));
    }

    @Test
    void shouldEvaluateStrategiesAccurately() {
        SupervisorApprovalStrategy supervisorStrategy = new SupervisorApprovalStrategy();
        ManagerApprovalStrategy managerStrategy = new ManagerApprovalStrategy();
        DirectorApprovalStrategy directorStrategy = new DirectorApprovalStrategy();
        CEOApprovalStrategy ceoStrategy = new CEOApprovalStrategy();

        assertTrue(supervisorStrategy.isApprovalRequired(new BigDecimal("100.00")));
        assertTrue(supervisorStrategy.canApprove(new BigDecimal("1000.00")));
        assertFalse(supervisorStrategy.canApprove(new BigDecimal("1000.01")));
        assertFalse(supervisorStrategy.isApprovalRequired(null));
        assertFalse(supervisorStrategy.canApprove(null));

        assertFalse(managerStrategy.isApprovalRequired(new BigDecimal("1000.00")));
        assertTrue(managerStrategy.isApprovalRequired(new BigDecimal("1000.01")));
        assertTrue(managerStrategy.canApprove(new BigDecimal("10000.00")));
        assertFalse(managerStrategy.canApprove(new BigDecimal("10000.01")));
        assertFalse(managerStrategy.isApprovalRequired(null));
        assertFalse(managerStrategy.canApprove(null));

        assertFalse(directorStrategy.isApprovalRequired(new BigDecimal("10000.00")));
        assertTrue(directorStrategy.isApprovalRequired(new BigDecimal("10000.01")));
        assertTrue(directorStrategy.canApprove(new BigDecimal("50000.00")));
        assertFalse(directorStrategy.canApprove(new BigDecimal("50000.01")));
        assertFalse(directorStrategy.isApprovalRequired(null));
        assertFalse(directorStrategy.canApprove(null));

        assertFalse(ceoStrategy.isApprovalRequired(new BigDecimal("50000.00")));
        assertTrue(ceoStrategy.isApprovalRequired(new BigDecimal("50000.01")));
        assertTrue(ceoStrategy.canApprove(new BigDecimal("999999999.99")));
        assertFalse(ceoStrategy.isApprovalRequired(null));
        assertFalse(ceoStrategy.canApprove(null));
    }
}

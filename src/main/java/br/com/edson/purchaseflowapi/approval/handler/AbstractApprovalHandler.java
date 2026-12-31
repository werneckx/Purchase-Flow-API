package br.com.edson.purchaseflowapi.approval.handler;

import br.com.edson.purchaseflowapi.approval.ApprovalStrategy;
import br.com.edson.purchaseflowapi.entity.PurchaseRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.Objects;

public abstract class AbstractApprovalHandler implements ApprovalHandler {

    private final Logger log = LoggerFactory.getLogger(getClass());

    private ApprovalHandler nextHandler;
    private final ApprovalStrategy strategy;

    protected AbstractApprovalHandler(ApprovalStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy, "A estratégia de aprovação não pode ser nula.");
    }

    @Override
    public final void setNext(ApprovalHandler approvalHandler) {
        this.nextHandler = approvalHandler;
    }

    @Override
    public ApprovalResult handle(PurchaseRequest purchaseRequest) {
        if (purchaseRequest == null || purchaseRequest.getAmount() == null) {
            return ApprovalResult.REJECTED;
        }

        BigDecimal amount = purchaseRequest.getAmount();
        if (!strategy.isApprovalRequired(amount)) {
            return forwardToNext(purchaseRequest);
        }

        ApprovalResult result = executeApproval(purchaseRequest);
        if (result != ApprovalResult.APPROVED) {
            log.info("{} interrompeu o fluxo com resultado {} para o valor R$ {}",
                    strategy.getApproverName(), result, amount);
            return result;
        }

        log.info("{} aprovou a solicitação no valor de R$ {}", strategy.getApproverName(), amount);

        if (strategy.canApprove(amount)) {
            return ApprovalResult.APPROVED;
        }

        return forwardToNext(purchaseRequest);
    }

    protected ApprovalResult executeApproval(PurchaseRequest purchaseRequest) {
        return ApprovalResult.APPROVED;
    }

    private ApprovalResult forwardToNext(PurchaseRequest purchaseRequest) {
        if (nextHandler != null) {
            return nextHandler.handle(purchaseRequest);
        }

        return ApprovalResult.NO_AUTHORITY;
    }
}

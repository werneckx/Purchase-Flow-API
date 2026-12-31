package br.com.edson.purchaseflowapi.approval.strategy;

import br.com.edson.purchaseflowapi.approval.ApprovalStrategy;

import java.math.BigDecimal;

public class SupervisorApprovalStrategy implements ApprovalStrategy {

    private static final BigDecimal LIMIT = new BigDecimal("1000.00");

    @Override
    public String getApproverName() {
        return "Supervisor";
    }

    @Override
    public boolean isApprovalRequired(BigDecimal amount) {
        return amount != null;
    }

    @Override
    public boolean canApprove(BigDecimal amount) {
        return amount != null && amount.compareTo(LIMIT) <= 0;
    }
}

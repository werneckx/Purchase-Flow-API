package br.com.edson.purchaseflowapi.approval.strategy;

import br.com.edson.purchaseflowapi.approval.ApprovalStrategy;

import java.math.BigDecimal;

public class CEOApprovalStrategy implements ApprovalStrategy {

    private static final BigDecimal MIN_AMOUNT = new BigDecimal("50000.00");

    @Override
    public String getApproverName() {
        return "CEO";
    }

    @Override
    public boolean isApprovalRequired(BigDecimal amount) {
        return amount != null && amount.compareTo(MIN_AMOUNT) > 0;
    }

    @Override
    public boolean canApprove(BigDecimal amount) {
        return amount != null;
    }
}

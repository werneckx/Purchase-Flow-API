package br.com.edson.purchaseflowapi.approval.strategy;

import br.com.edson.purchaseflowapi.approval.ApprovalStrategy;

import java.math.BigDecimal;

public class DirectorApprovalStrategy implements ApprovalStrategy {

    private static final BigDecimal MIN_AMOUNT = new BigDecimal("10000.00");
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("50000.00");

    @Override
    public String getApproverName() {
        return "Diretor";
    }

    @Override
    public boolean isApprovalRequired(BigDecimal amount) {
        return amount != null && amount.compareTo(MIN_AMOUNT) > 0;
    }

    @Override
    public boolean canApprove(BigDecimal amount) {
        return amount != null && amount.compareTo(MAX_AMOUNT) <= 0;
    }
}

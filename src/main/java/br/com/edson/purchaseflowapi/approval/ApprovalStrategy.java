package br.com.edson.purchaseflowapi.approval;

import java.math.BigDecimal;

public interface ApprovalStrategy {
    String getApproverName();
    boolean isApprovalRequired(BigDecimal amount);
    boolean canApprove(BigDecimal amount);
}

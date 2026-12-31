package br.com.edson.purchaseflowapi.approval.handler;

import br.com.edson.purchaseflowapi.entity.PurchaseRequest;

public interface ApprovalHandler {

    // Define o próximo responsável pela aprovação
    void setNext(ApprovalHandler approvalHandler);

    // Processa a solicitação de compra
    ApprovalResult handle(PurchaseRequest purchaseRequest);
}
package br.com.edson.purchaseflowapi.exception;

public class PurchaseRequestNotFoundException extends RuntimeException {
    public PurchaseRequestNotFoundException(String message) {
        super(message);
    }
}

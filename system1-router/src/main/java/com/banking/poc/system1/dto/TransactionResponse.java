package com.banking.poc.system1.dto;

public class TransactionResponse {
    private String status;    // e.g., "SUCCESS"/"FAILED"
    private String message;   // human readable
    private Double newBalance;

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Double getNewBalance() { return newBalance; }
    public void setNewBalance(Double newBalance) { this.newBalance = newBalance; }
}

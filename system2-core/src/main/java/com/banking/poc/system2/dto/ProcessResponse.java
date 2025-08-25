package com.banking.poc.system2.dto;

public class ProcessResponse {
    public String status;      // APPROVED | DECLINED
    public String reason;      // null if approved
    public Double new_balance; // on approved
    public Double newBalance; 
    public String message;
}

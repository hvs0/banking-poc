package com.banking.poc.system2.dto;

public class ProcessRequest {
    public String card_number;
    public String pin;
    public Double amount;
    public String type; // "withdraw" | "topup"
}

package com.backend.Entities.DTO;

import com.backend.Entities.Domain.Payment;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

@Getter
public class BankInfo {
    @Value("${bankinfo.bank}") private String bank;
    @Value("${bankinfo.account-name}") private String account_name;
    @Value("${bankinfo.account-number}") private String account_number;
    private final BigDecimal amount;
    private final String content;

    public BankInfo(Payment payment) {
        this.amount = payment.getAmount();
        this.content = "JOBLINK "+payment.getTransactionCode();
    }
}

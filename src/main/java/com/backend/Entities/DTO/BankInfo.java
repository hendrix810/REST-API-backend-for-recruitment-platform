package com.backend.Entities.DTO;

import com.backend.Entities.Domain.Payment;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BankInfo {
    @Value("${bankinfo.bank_id}") private String bank_id;
    @Value("${bankinfo.account_name}")private String bank_name;
    @Value("${bankinfo.account_name}") private String account_name;
    @Value("${bankinfo.account_number}") private String account_number;
    @Value("${bankinfo.bank_branch}") private String bank_branch;
    @Value("${bankinfo.qr_template}") private String qr_template;
    private BigDecimal amount;
    private String content;

    public BankInfo(Payment payment) {
        this.amount = payment.getAmount();
        this.content = STR."JOBLINK \{payment.getTransactionCode()}";
    }
    public BankInfo(){}
}

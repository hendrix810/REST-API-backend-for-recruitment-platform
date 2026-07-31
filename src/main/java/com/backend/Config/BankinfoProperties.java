package com.backend.Config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "bankinfo")
public class BankinfoProperties {
    private String bank_id;
    private String bank_name;
    private String account_number;
    private String account_name;
    private String bank_branch;
    private String qr_template;
}

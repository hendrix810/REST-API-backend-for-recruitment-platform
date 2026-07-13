package com.backend.Config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "bankinfo")
public class BankinfoProperties {
    private String bank;
    private String account_number;
    private String account_name;
}

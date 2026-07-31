package com.backend.Entities.DTO;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class RevenueGetResponse {
    private BigDecimal totalRevenue;
    private BigDecimal monthRevenue;
    private int activeSubscriptions;
    private int pendingPayments;
    private List<MonthlyRevenue> monthlyRevenue;
    private List<PackageRevenue> byPackage;

    @Getter
    @Setter
    public static class MonthlyRevenue {
        private String month;
        private BigDecimal revenue;
        private int count;

        public MonthlyRevenue(String month, BigDecimal revenue, int count) {
            this.month = month;
            this.revenue = revenue;
            this.count = count;
        }
    }

    @Getter
    @Setter
    public static class PackageRevenue {
        private String name;
        private String code;
        private int count;
        private BigDecimal revenue;

        public PackageRevenue(String name, String code, int count, BigDecimal revenue) {
            this.name = name;
            this.code = code;
            this.count = count;
            this.revenue = revenue;
        }
    }
}

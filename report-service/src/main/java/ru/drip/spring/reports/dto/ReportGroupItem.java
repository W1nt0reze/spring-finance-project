package ru.drip.spring.reports.dto;

import java.math.BigDecimal;

public record ReportGroupItem(String name, BigDecimal income, BigDecimal expense, BigDecimal balance) {
}

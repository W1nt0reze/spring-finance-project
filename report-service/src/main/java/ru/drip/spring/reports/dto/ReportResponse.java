package ru.drip.spring.reports.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ReportResponse(LocalDate fromDate, LocalDate toDate, BigDecimal income, BigDecimal expense,
                             BigDecimal balance, List<ReportGroupItem> byCategory,
                             List<ReportGroupItem> byMember, List<TransactionItem> transactions) {
}

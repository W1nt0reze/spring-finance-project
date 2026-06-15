package ru.drip.spring.reports.dto;

import jakarta.validation.constraints.AssertTrue;
import java.time.LocalDate;
import java.util.List;

public record ReportFilter(LocalDate fromDate, LocalDate toDate, Long groupId, List<Long> userIds) {
    @AssertTrue(message = "Дата начала не должна быть позже даты окончания")
    public boolean isPeriodValid() {
        return fromDate == null || toDate == null || !fromDate.isAfter(toDate);
    }
}

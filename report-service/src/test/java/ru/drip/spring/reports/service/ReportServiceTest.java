package ru.drip.spring.reports.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import ru.drip.spring.reports.dto.TransactionItem;

class ReportServiceTest {
    @Test
    void transactionItemCarriesAmountForAggregation() {
        TransactionItem item = new TransactionItem(1L, BigDecimal.TEN, "INCOME", null, "Salary",
                2L, "Work", 3L, null);

        assertThat(List.of(item).get(0).amount()).isEqualByComparingTo("10");
    }
}

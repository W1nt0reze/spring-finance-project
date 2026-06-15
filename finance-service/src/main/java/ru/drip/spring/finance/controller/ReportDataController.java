package ru.drip.spring.finance.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.drip.spring.finance.dto.ReportFilter;
import ru.drip.spring.finance.dto.TransactionResponse;
import ru.drip.spring.finance.security.AppPrincipal;
import ru.drip.spring.finance.service.TransactionService;

@RestController
@RequestMapping("/api/internal/report-data")
public class ReportDataController {
    private final TransactionService transactionService;

    public ReportDataController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping("/transactions")
    public List<TransactionResponse> transactions(@AuthenticationPrincipal AppPrincipal principal,
                                                  @Valid ReportFilter filter) {
        return transactionService.reportTransactions(principal.userId(), filter);
    }
}

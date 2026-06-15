package ru.drip.spring.finance.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.drip.spring.finance.dto.TransactionFilter;
import ru.drip.spring.finance.dto.TransactionRequest;
import ru.drip.spring.finance.dto.TransactionResponse;
import ru.drip.spring.finance.dto.ReportFilter;
import ru.drip.spring.finance.security.AppPrincipal;
import ru.drip.spring.finance.service.TransactionService;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse create(@AuthenticationPrincipal AppPrincipal principal,
                                      @Valid @RequestBody TransactionRequest request) {
        return transactionService.create(principal.userId(), request);
    }

    @GetMapping
    public Page<TransactionResponse> list(@AuthenticationPrincipal AppPrincipal principal,
                                          TransactionFilter filter, Pageable pageable) {
        return transactionService.list(principal.userId(), filter, pageable);
    }

    @GetMapping("/visible-report")
    public java.util.List<TransactionResponse> visibleReport(@AuthenticationPrincipal AppPrincipal principal,
                                                             @Valid ReportFilter filter) {
        return transactionService.visibleReportTransactions(principal.userId(), filter);
    }

    @GetMapping("/{id}")
    public TransactionResponse get(@AuthenticationPrincipal AppPrincipal principal, @PathVariable Long id) {
        return transactionService.get(principal.userId(), id);
    }

    @PutMapping("/{id}")
    public TransactionResponse update(@AuthenticationPrincipal AppPrincipal principal, @PathVariable Long id,
                                      @Valid @RequestBody TransactionRequest request) {
        return transactionService.update(principal.userId(), id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@AuthenticationPrincipal AppPrincipal principal, @PathVariable Long id) {
        transactionService.delete(principal.userId(), id);
    }
}

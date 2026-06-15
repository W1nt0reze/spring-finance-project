package ru.drip.spring.reports.service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import ru.drip.spring.reports.dto.ReportFilter;
import ru.drip.spring.reports.dto.ReportGroupItem;
import ru.drip.spring.reports.dto.ReportResponse;
import ru.drip.spring.reports.dto.TransactionItem;

@Service
public class ReportService {
    private static final String INCOME = "INCOME";
    private static final String EXPENSE = "EXPENSE";
    private static final String CSV_HEADER = "id,date,type,amount,category,userId,groupId,description\n";

    private final RestClient financeRestClient;

    public ReportService(RestClient financeRestClient) {
        this.financeRestClient = financeRestClient;
    }

    public ReportResponse summary(String authorization, ReportFilter filter) {
        List<TransactionItem> transactions = loadTransactions(authorization, filter);
        MoneySummary total = summarize(transactions);
        return new ReportResponse(filter.fromDate(), filter.toDate(), total.income(), total.expense(), total.balance(),
                groupByCategory(transactions), groupByMember(transactions), transactions);
    }

    public String exportCsv(String authorization, ReportFilter filter) {
        StringBuilder csv = new StringBuilder(CSV_HEADER);
        for (TransactionItem item : loadTransactions(authorization, filter)) {
            appendCsvLine(csv, item);
        }
        return csv.toString();
    }

    private List<TransactionItem> loadTransactions(String authorization, ReportFilter filter) {
        TransactionPage page = financeRestClient.get()
                .uri(uri -> {
                    uri.path("/api/transactions")
                            .queryParamIfPresent("fromDate", java.util.Optional.ofNullable(filter.fromDate()))
                            .queryParamIfPresent("toDate", java.util.Optional.ofNullable(filter.toDate()))
                            .queryParamIfPresent("groupId", java.util.Optional.ofNullable(filter.groupId()))
                            .queryParam("size", 1000);
                    return uri.build();
                })
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .retrieve()
                .body(TransactionPage.class);
        return page == null || page.content() == null ? List.of() : page.content();
    }

    private List<ReportGroupItem> groupByCategory(List<TransactionItem> transactions) {
        return group(transactions, TransactionItem::categoryName);
    }

    private List<ReportGroupItem> groupByMember(List<TransactionItem> transactions) {
        return group(transactions, item -> String.valueOf(item.userId()));
    }

    private List<ReportGroupItem> group(List<TransactionItem> transactions,
                                        java.util.function.Function<TransactionItem, String> classifier) {
        Map<String, List<TransactionItem>> grouped = transactions.stream().collect(Collectors.groupingBy(classifier));
        return grouped.entrySet().stream()
                .map(entry -> {
                    MoneySummary summary = summarize(entry.getValue());
                    return new ReportGroupItem(entry.getKey(), summary.income(), summary.expense(), summary.balance());
                })
                .sorted(Comparator.comparing(ReportGroupItem::name))
                .toList();
    }

    private MoneySummary summarize(List<TransactionItem> transactions) {
        BigDecimal income = sum(transactions, INCOME);
        BigDecimal expense = sum(transactions, EXPENSE);
        return new MoneySummary(income, expense, income.subtract(expense));
    }

    private BigDecimal sum(List<TransactionItem> transactions, String type) {
        return transactions.stream()
                .filter(item -> type.equals(item.type()))
                .map(TransactionItem::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void appendCsvLine(StringBuilder csv, TransactionItem item) {
        csv.append(item.id()).append(',')
                .append(item.date()).append(',')
                .append(item.type()).append(',')
                .append(item.amount()).append(',')
                .append(escape(item.categoryName())).append(',')
                .append(item.userId()).append(',')
                .append(item.groupId() == null ? "" : item.groupId()).append(',')
                .append(escape(item.description()))
                .append('\n');
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private record MoneySummary(BigDecimal income, BigDecimal expense, BigDecimal balance) {
    }

    private record TransactionPage(List<TransactionItem> content) {
    }
}

package ru.drip.spring.finance.service;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.drip.spring.finance.dto.ReportFilter;
import ru.drip.spring.finance.dto.TransactionFilter;
import ru.drip.spring.finance.dto.TransactionRequest;
import ru.drip.spring.finance.dto.TransactionResponse;
import ru.drip.spring.finance.exception.BusinessRuleException;
import ru.drip.spring.finance.exception.NotFoundException;
import ru.drip.spring.finance.model.Category;
import ru.drip.spring.finance.model.Transaction;
import ru.drip.spring.finance.repository.TransactionRepository;

@Service
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final CategoryService categoryService;
    private final GroupService groupService;

    public TransactionService(TransactionRepository transactionRepository, CategoryService categoryService,
                              GroupService groupService) {
        this.transactionRepository = transactionRepository;
        this.categoryService = categoryService;
        this.groupService = groupService;
    }

    @Transactional
    public TransactionResponse create(Long userId, TransactionRequest request) {
        Transaction transaction = new Transaction();
        fill(transaction, userId, request);
        return toResponse(transactionRepository.save(transaction));
    }

    public Page<TransactionResponse> list(Long userId, TransactionFilter filter, Pageable pageable) {
        Long searchUserId = filter.groupId() == null ? userId : null;
        if (filter.groupId() != null) {
            groupService.requireMember(userId, filter.groupId());
        }
        return transactionRepository.search(searchUserId, filter.groupId(), filter.categoryId(), filter.type(),
                filter.fromDate(), filter.toDate(), pageable).map(this::toResponse);
    }

    public TransactionResponse get(Long userId, Long id) {
        return toResponse(findVisible(userId, id));
    }

    @Transactional
    public TransactionResponse update(Long userId, Long id, TransactionRequest request) {
        Transaction transaction = findEditable(userId, id);
        fill(transaction, userId, request);
        return toResponse(transaction);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        transactionRepository.delete(findEditable(userId, id));
    }

    public List<TransactionResponse> reportTransactions(Long requesterId, ReportFilter filter) {
        if (filter.groupId() != null) {
            groupService.requireMember(requesterId, filter.groupId());
        }
        boolean requestedUserIdsEmpty = filter.userIds() == null || filter.userIds().isEmpty();
        List<Transaction> transactions = loadTransactionsForReport(requesterId, filter, requestedUserIdsEmpty);
        return transactions
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<TransactionResponse> visibleReportTransactions(Long requesterId, ReportFilter filter) {
        java.util.Map<Long, Transaction> transactions = new java.util.LinkedHashMap<>();
        transactionRepository.reportDataForUsers(null, filter.fromDate(), filter.toDate(), List.of(requesterId))
                .forEach(transaction -> transactions.put(transaction.getId(), transaction));
        groupService.groupIdsForUser(requesterId).forEach(groupId ->
                transactionRepository.reportDataForGroup(groupId, filter.fromDate(), filter.toDate())
                        .forEach(transaction -> transactions.put(transaction.getId(), transaction)));
        return transactions.values().stream()
                .map(this::toResponse)
                .toList();
    }

    private List<Transaction> loadTransactionsForReport(Long requesterId, ReportFilter filter, boolean userIdsEmpty) {
        if (filter.groupId() != null && userIdsEmpty) {
            return transactionRepository.reportDataForGroup(filter.groupId(), filter.fromDate(), filter.toDate());
        }
        List<Long> userIds = resolveReportUserIds(requesterId, filter, userIdsEmpty);
        return transactionRepository.reportDataForUsers(filter.groupId(), filter.fromDate(), filter.toDate(), userIds);
    }

    private List<Long> resolveReportUserIds(Long requesterId, ReportFilter filter, boolean userIdsEmpty) {
        if (filter.groupId() == null) {
            if (!userIdsEmpty && !filter.userIds().equals(List.of(requesterId))) {
                throw new AccessDeniedException("Personal report can include only current user");
            }
            return List.of(requesterId);
        }
        requireSelectedUsersBelongToGroup(filter.userIds(), filter.groupId());
        return filter.userIds();
    }

    private void fill(Transaction transaction, Long userId, TransactionRequest request) {
        Category category = categoryService.getVisibleCategory(userId, request.categoryId());
        Long groupId = request.groupId() == null ? category.getGroupId() : request.groupId();
        if (groupId != null) {
            groupService.requireMember(userId, groupId);
        }
        ensureCategoryFitsTransaction(category, request, groupId);
        transaction.setAmount(request.amount());
        transaction.setType(request.type());
        transaction.setDate(request.date());
        transaction.setDescription(request.description());
        transaction.setCategory(category);
        transaction.setUserId(userId);
        transaction.setGroupId(groupId);
    }

    private void requireSelectedUsersBelongToGroup(List<Long> userIds, Long groupId) {
        userIds.forEach(userId -> groupService.requireMember(userId, groupId));
    }

    private void ensureCategoryFitsTransaction(Category category, TransactionRequest request, Long groupId) {
        boolean personalCategoryUsedInsideGroup = category.getGroupId() == null && groupId != null;
        if (personalCategoryUsedInsideGroup) {
            throw new BusinessRuleException("Personal category can be used only for personal transaction");
        }
        boolean categoryBelongsToAnotherGroup = category.getGroupId() != null
                && !category.getGroupId().equals(groupId);
        if (categoryBelongsToAnotherGroup) {
            throw new BusinessRuleException("Group category can be used only inside its group");
        }
        if (category.getType() != request.type()) {
            throw new BusinessRuleException("Transaction type must match category type");
        }
    }

    private Transaction findVisible(Long userId, Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Transaction not found"));
        if (transaction.getUserId().equals(userId)) {
            return transaction;
        }
        if (transaction.getGroupId() != null) {
            groupService.requireMember(userId, transaction.getGroupId());
            return transaction;
        }
        throw new AccessDeniedException("No access to transaction");
    }

    private Transaction findEditable(Long userId, Long id) {
        Transaction transaction = findVisible(userId, id);
        if (!transaction.getUserId().equals(userId)) {
            throw new AccessDeniedException("Only transaction owner can edit or delete it");
        }
        return transaction;
    }

    private TransactionResponse toResponse(Transaction transaction) {
        return new TransactionResponse(transaction.getId(), transaction.getAmount(), transaction.getType(),
                transaction.getDate(), transaction.getDescription(), transaction.getCategory().getId(),
                transaction.getCategory().getName(), transaction.getUserId(), transaction.getGroupId(),
                transaction.getCreatedAt(), transaction.getUpdatedAt());
    }
}

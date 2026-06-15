package ru.drip.spring.finance.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.access.AccessDeniedException;
import ru.drip.spring.finance.dto.ReportFilter;
import ru.drip.spring.finance.dto.TransactionRequest;
import ru.drip.spring.finance.dto.TransactionResponse;
import ru.drip.spring.finance.model.Category;
import ru.drip.spring.finance.model.Transaction;
import ru.drip.spring.finance.model.TransactionType;
import ru.drip.spring.finance.repository.TransactionRepository;

class TransactionAccessTest {
    @Test
    void deniesForeignPersonalTransaction() {
        TransactionRepository transactionRepository = mock(TransactionRepository.class);
        CategoryService categoryService = mock(CategoryService.class);
        GroupService groupService = mock(GroupService.class);
        TransactionService service = new TransactionService(transactionRepository, categoryService, groupService);

        Transaction transaction = new Transaction();
        transaction.setUserId(10L);
        when(transactionRepository.findById(1L)).thenReturn(Optional.of(transaction));

        assertThatThrownBy(() -> service.get(99L, 1L))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void usesCategoryGroupWhenRequestDoesNotContainGroupId() {
        TransactionRepository transactionRepository = mock(TransactionRepository.class);
        CategoryService categoryService = mock(CategoryService.class);
        GroupService groupService = mock(GroupService.class);
        TransactionService service = new TransactionService(transactionRepository, categoryService, groupService);

        Category category = new Category();
        category.setName("Products");
        category.setType(TransactionType.EXPENSE);
        category.setGroupId(3L);

        when(categoryService.getVisibleCategory(7L, 5L)).thenReturn(category);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransactionRequest request = new TransactionRequest(
                BigDecimal.TEN, TransactionType.EXPENSE, LocalDate.now(), "Milk", 5L, null);

        service.create(7L, request);

        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository).save(captor.capture());
        verify(groupService).requireMember(7L, 3L);
        assertThat(captor.getValue().getGroupId()).isEqualTo(3L);
    }

    @Test
    void visibleReportDoesNotDuplicateOwnGroupTransaction() throws Exception {
        TransactionRepository transactionRepository = mock(TransactionRepository.class);
        CategoryService categoryService = mock(CategoryService.class);
        GroupService groupService = mock(GroupService.class);
        TransactionService service = new TransactionService(transactionRepository, categoryService, groupService);

        Transaction transaction = transaction(100L, 7L, 3L);

        when(transactionRepository.reportDataForUsers(null, null, null, List.of(7L)))
                .thenReturn(List.of(transaction));
        when(groupService.groupIdsForUser(7L)).thenReturn(List.of(3L));
        when(transactionRepository.reportDataForGroup(3L, null, null))
                .thenReturn(List.of(transaction));

        List<TransactionResponse> response = service.visibleReportTransactions(7L, new ReportFilter(null, null, null, null));

        assertThat(response).hasSize(1);
        assertThat(response.get(0).id()).isEqualTo(100L);
    }

    private Transaction transaction(Long id, Long userId, Long groupId) throws Exception {
        Category category = new Category();
        category.setName("Products");
        category.setType(TransactionType.EXPENSE);

        Transaction transaction = new Transaction();
        setId(transaction, id);
        transaction.setAmount(BigDecimal.TEN);
        transaction.setType(TransactionType.EXPENSE);
        transaction.setDate(LocalDate.now());
        transaction.setCategory(category);
        transaction.setUserId(userId);
        transaction.setGroupId(groupId);
        return transaction;
    }

    private void setId(Transaction transaction, Long id) throws Exception {
        Field field = Transaction.class.getDeclaredField("id");
        field.setAccessible(true);
        field.set(transaction, id);
    }
}

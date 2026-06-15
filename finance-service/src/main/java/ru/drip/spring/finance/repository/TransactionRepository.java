package ru.drip.spring.finance.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.drip.spring.finance.model.Transaction;
import ru.drip.spring.finance.model.TransactionType;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    @EntityGraph(attributePaths = "category")
    @Query("""
            select t from Transaction t
            where (:userId is null or t.userId = :userId)
              and (:groupId is null or t.groupId = :groupId)
              and (:categoryId is null or t.category.id = :categoryId)
              and (:type is null or t.type = :type)
              and (:fromDate is null or t.date >= :fromDate)
              and (:toDate is null or t.date <= :toDate)
            """)
    Page<Transaction> search(@Param("userId") Long userId,
                             @Param("groupId") Long groupId,
                             @Param("categoryId") Long categoryId,
                             @Param("type") TransactionType type,
                             @Param("fromDate") LocalDate fromDate,
                             @Param("toDate") LocalDate toDate,
                             Pageable pageable);

    @EntityGraph(attributePaths = "category")
    @Query("""
            select t from Transaction t
            where (:groupId is null or t.groupId = :groupId)
              and (:fromDate is null or t.date >= :fromDate)
              and (:toDate is null or t.date <= :toDate)
              and t.userId in :userIds
            order by t.date desc, t.id desc
            """)
    List<Transaction> reportDataForUsers(@Param("groupId") Long groupId,
                                         @Param("fromDate") LocalDate fromDate,
                                         @Param("toDate") LocalDate toDate,
                                         @Param("userIds") List<Long> userIds);

    @EntityGraph(attributePaths = "category")
    @Query("""
            select t from Transaction t
            where t.groupId = :groupId
              and (:fromDate is null or t.date >= :fromDate)
              and (:toDate is null or t.date <= :toDate)
            order by t.date desc, t.id desc
            """)
    List<Transaction> reportDataForGroup(@Param("groupId") Long groupId,
                                         @Param("fromDate") LocalDate fromDate,
                                         @Param("toDate") LocalDate toDate);
}

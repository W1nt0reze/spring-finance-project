package ru.drip.spring.finance.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.drip.spring.finance.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByOwnerId(Long ownerId);

    List<Category> findByOwnerIdOrGroupIdIn(Long ownerId, List<Long> groupIds);
}

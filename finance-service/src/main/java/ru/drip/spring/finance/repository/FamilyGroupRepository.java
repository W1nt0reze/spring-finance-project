package ru.drip.spring.finance.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.drip.spring.finance.model.FamilyGroup;

public interface FamilyGroupRepository extends JpaRepository<FamilyGroup, Long> {
}

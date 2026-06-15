package ru.drip.spring.finance.service;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import ru.drip.spring.finance.model.Category;
import ru.drip.spring.finance.repository.CategoryRepository;

class CategoryServiceTest {
    @Test
    void listsPersonalCategoriesWhenUserHasNoGroups() {
        CategoryRepository categoryRepository = mock(CategoryRepository.class);
        GroupService groupService = mock(GroupService.class);
        CategoryService service = new CategoryService(categoryRepository, groupService);

        when(groupService.groupIdsForUser(7L)).thenReturn(List.of());
        when(categoryRepository.findByOwnerId(7L)).thenReturn(List.of(new Category()));

        service.list(7L);

        verify(categoryRepository).findByOwnerId(7L);
        verify(categoryRepository, never()).findByOwnerIdOrGroupIdIn(7L, List.of());
    }
}

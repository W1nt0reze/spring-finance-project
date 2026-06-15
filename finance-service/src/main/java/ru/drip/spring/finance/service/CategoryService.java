package ru.drip.spring.finance.service;

import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.drip.spring.finance.dto.CategoryRequest;
import ru.drip.spring.finance.dto.CategoryResponse;
import ru.drip.spring.finance.exception.NotFoundException;
import ru.drip.spring.finance.model.Category;
import ru.drip.spring.finance.repository.CategoryRepository;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final GroupService groupService;

    public CategoryService(CategoryRepository categoryRepository, GroupService groupService) {
        this.categoryRepository = categoryRepository;
        this.groupService = groupService;
    }

    @Transactional
    public CategoryResponse create(Long userId, CategoryRequest request) {
        if (request.groupId() != null) {
            groupService.requireMember(userId, request.groupId());
        }
        Category category = new Category();
        category.setName(request.name());
        category.setType(request.type());
        category.setOwnerId(userId);
        category.setGroupId(request.groupId());
        return toResponse(categoryRepository.save(category));
    }

    public List<CategoryResponse> list(Long userId) {
        List<Long> groupIds = groupService.groupIdsForUser(userId);
        List<Category> categories = groupIds.isEmpty()
                ? categoryRepository.findByOwnerId(userId)
                : categoryRepository.findByOwnerIdOrGroupIdIn(userId, groupIds);
        return categories.stream()
                .map(this::toResponse)
                .toList();
    }

    public Category getVisibleCategory(Long userId, Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("Category not found"));
        if (category.getOwnerId().equals(userId)) {
            return category;
        }
        if (category.getGroupId() != null) {
            groupService.requireMember(userId, category.getGroupId());
            return category;
        }
        throw new AccessDeniedException("No access to category");
    }

    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getName(), category.getType(), category.getOwnerId(),
                category.getGroupId(), category.isDefault());
    }
}

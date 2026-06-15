package ru.drip.spring.finance.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.drip.spring.finance.dto.CategoryRequest;
import ru.drip.spring.finance.dto.CategoryResponse;
import ru.drip.spring.finance.security.AppPrincipal;
import ru.drip.spring.finance.service.CategoryService;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse create(@AuthenticationPrincipal AppPrincipal principal,
                                   @Valid @RequestBody CategoryRequest request) {
        return categoryService.create(principal.userId(), request);
    }

    @GetMapping
    public List<CategoryResponse> list(@AuthenticationPrincipal AppPrincipal principal) {
        return categoryService.list(principal.userId());
    }
}

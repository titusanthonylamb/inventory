package com.tituslamb.inventory.controller;

import com.tituslamb.inventory.dto.CategoryRequest;
import com.tituslamb.inventory.dto.CategoryResponse;
import com.tituslamb.inventory.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;
    }

    @GetMapping
    public List<CategoryResponse> list() {
        return service.findAll().stream().map(CategoryResponse::from).toList();
    }

    @GetMapping("/{id}")
    public CategoryResponse get(@PathVariable("id") Long id) {
        return CategoryResponse.from(service.get(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse create(@Valid @RequestBody CategoryRequest request) {
        return CategoryResponse.from(service.create(request.name()));
    }

    @PutMapping("/{id}")
    public CategoryResponse rename(@PathVariable("id") Long id,
                                   @Valid @RequestBody CategoryRequest request) {
        return CategoryResponse.from(service.rename(id, request.name()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        service.delete(id);
    }
}

package com.tituslamb.inventory.service;

import com.tituslamb.inventory.exception.ConflictException;
import com.tituslamb.inventory.exception.NotFoundException;
import com.tituslamb.inventory.model.Category;
import com.tituslamb.inventory.repository.CategoryRepository;
import com.tituslamb.inventory.repository.ItemRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categories;
    private final ItemRepository items;

    public CategoryService(CategoryRepository categories, ItemRepository items) {
        this.categories = categories;
        this.items = items;
    }

    @Transactional(readOnly = true)
    public List<Category> findAll() {
        return categories.findAll(Sort.by("name"));
    }

    @Transactional(readOnly = true)
    public Category get(Long id) {
        return categories.findById(id)
            .orElseThrow(() -> new NotFoundException("Category " + id + " not found"));
    }

    @Transactional
    public Category create(String name) {
        String clean = name.trim();
        if (categories.existsByName(clean)) {
            throw new ConflictException("Category '" + clean + "' already exists");
        }
        return categories.save(new Category(clean));
    }

    @Transactional
    public Category rename(Long id, String name) {
        Category category = get(id);
        String clean = name.trim();
        if (!category.getName().equals(clean) && categories.existsByName(clean)) {
            throw new ConflictException("Category '" + clean + "' already exists");
        }
        category.setName(clean);    // dirty checking saves this automatically
        return category;
    }

    @Transactional
    public void delete(Long id) {
        Category category = get(id);
        if (items.existsByCategoryId(id)) {
            throw new ConflictException(
                "Can't delete '" + category.getName() + "' because it still has items");
        }
        categories.delete(category);
    }
}

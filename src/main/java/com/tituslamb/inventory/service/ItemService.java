package com.tituslamb.inventory.service;

import com.tituslamb.inventory.dto.ItemRequest;
import com.tituslamb.inventory.exception.ConflictException;
import com.tituslamb.inventory.exception.NotFoundException;
import com.tituslamb.inventory.model.Category;
import com.tituslamb.inventory.model.Item;
import com.tituslamb.inventory.repository.ItemRepository;
import com.tituslamb.inventory.repository.StockMovementRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ItemService {

    private final ItemRepository items;
    private final StockMovementRepository movements;
    private final CategoryService categories;

    public ItemService(ItemRepository items, StockMovementRepository movements,
                       CategoryService categories) {
        this.items = items;
        this.movements = movements;
        this.categories = categories;
    }

    @Transactional(readOnly = true)
    public List<Item> findAll(Long categoryId) {
        if (categoryId != null) {
            categories.get(categoryId);   // 404 if the category doesn't exist
            return items.findByCategoryId(categoryId);
        }
        return items.findAll(Sort.by("name"));
    }

    @Transactional(readOnly = true)
    public Item get(Long id) {
        return items.findById(id)
            .orElseThrow(() -> new NotFoundException("Item " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public List<Item> lowStock() {
        return items.findLowStock();
    }

    @Transactional
    public Item create(ItemRequest req) {
        String sku = req.sku().trim().toUpperCase();
        if (items.existsBySku(sku)) {
            throw new ConflictException("SKU '" + sku + "' is already in use");
        }
        Category category = categories.get(req.categoryId());
        return items.save(new Item(req.name().trim(), sku, req.unit().trim(),
                                   req.reorderThreshold(), category));
    }

    @Transactional
    public Item update(Long id, ItemRequest req) {
        Item item = get(id);
        String sku = req.sku().trim().toUpperCase();
        if (!item.getSku().equals(sku) && items.existsBySku(sku)) {
            throw new ConflictException("SKU '" + sku + "' is already in use");
        }
        item.setName(req.name().trim());
        item.setSku(sku);
        item.setUnit(req.unit().trim());
        item.setReorderThreshold(req.reorderThreshold());
        item.setCategory(categories.get(req.categoryId()));
        return item;   // dirty checking saves it
    }

    @Transactional
    public void delete(Long id) {
        Item item = get(id);
        if (movements.existsByItemId(id)) {
            throw new ConflictException(
                "Can't delete '" + item.getName() + "' because it has stock history");
        }
        items.delete(item);
    }
}
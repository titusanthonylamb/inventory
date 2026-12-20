package com.tituslamb.inventory.controller;

import com.tituslamb.inventory.dto.*;
import com.tituslamb.inventory.service.ItemService;
import com.tituslamb.inventory.service.StockService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;
    private final StockService stockService;

    public ItemController(ItemService itemService, StockService stockService) {
        this.itemService = itemService;
        this.stockService = stockService;
    }

    @GetMapping
    public List<ItemResponse> list(@RequestParam(name = "categoryId", required = false) Long categoryId) {
        return itemService.findAll(categoryId).stream().map(ItemResponse::from).toList();
    }

    @GetMapping("/low-stock")
    public List<ItemResponse> lowStock() {
        return itemService.lowStock().stream().map(ItemResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ItemResponse get(@PathVariable("id") Long id) {
        return ItemResponse.from(itemService.get(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ItemResponse create(@Valid @RequestBody ItemRequest request) {
        return ItemResponse.from(itemService.create(request));
    }

    @PutMapping("/{id}")
    public ItemResponse update(@PathVariable("id") Long id, @Valid @RequestBody ItemRequest request) {
        return ItemResponse.from(itemService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        itemService.delete(id);
    }

    @GetMapping("/{id}/movements")
    public List<MovementResponse> history(@PathVariable("id") Long id) {
        return stockService.history(id).stream().map(MovementResponse::from).toList();
    }

    @PostMapping("/{id}/movements")
    @ResponseStatus(HttpStatus.CREATED)
    public MovementResponse recordMovement(@PathVariable("id") Long id,
                                           @Valid @RequestBody MovementRequest request) {
        return MovementResponse.from(
            stockService.recordMovement(id, request.type(), request.quantity(), request.note()));
    }
}
package com.tituslamb.inventory.config;

import com.tituslamb.inventory.model.*;
import com.tituslamb.inventory.repository.*;
import com.tituslamb.inventory.service.StockService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Profile;

@Component
@Profile("!test")   // don't run when the "test" profile is active
public class DataSeeder implements CommandLineRunner {

    private final CategoryRepository categories;
    private final ItemRepository items;
    private final StockMovementRepository movements;
    private final StockService stock;

    public DataSeeder(CategoryRepository categories, ItemRepository items,
                      StockMovementRepository movements, StockService stock) {
        this.categories = categories;
        this.items = items;
        this.movements = movements;
        this.stock = stock;
    }

    @Override
    public void run(String... args) {
        if (categories.count() > 0) {
            return;   // already has data, don't seed again
        }

        Category cleaning = categories.save(new Category("Cleaning supplies"));
        Category paper = categories.save(new Category("Paper goods"));

        Item gloves = items.save(new Item("Nitrile gloves", "CLN-001", "boxes", 5, cleaning));
        Item towels = items.save(new Item("Paper towels", "PPR-001", "rolls", 10, paper));

        stock.recordMovement(gloves.getId(), MovementType.RECEIVED, 12, "Initial stock");
        stock.recordMovement(towels.getId(), MovementType.RECEIVED, 8, "Initial stock");
    }
}
package com.tituslamb.inventory;

import com.tituslamb.inventory.model.Category;
import com.tituslamb.inventory.model.Item;
import com.tituslamb.inventory.repository.CategoryRepository;
import com.tituslamb.inventory.repository.ItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional          // each test's data is rolled back afterward
class ItemApiTest {

    @Autowired MockMvc mvc;
    @Autowired CategoryRepository categories;
    @Autowired ItemRepository items;

    private Item gloves;
    private Category cleaning;

    @BeforeEach
    void setUp() {
        cleaning = categories.save(new Category("Cleaning"));
        gloves = items.save(new Item("Gloves", "CLN-001", "boxes", 5, cleaning));
    }

    @Test
    void recordingStock_updatesQuantity() throws Exception {
        mvc.perform(post("/api/items/{id}/movements", gloves.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    { "type": "RECEIVED", "quantity": 12, "note": "Delivery" }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.quantityChange").value(12));

        mvc.perform(get("/api/items/{id}", gloves.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.quantityOnHand").value(12))
            .andExpect(jsonPath("$.lowStock").value(false));
    }

    @Test
    void usingMoreThanOnHand_returns400_andStockIsUnchanged() throws Exception {
        mvc.perform(post("/api/items/{id}/movements", gloves.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    { "type": "USED", "quantity": 1 }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("Not enough stock")));

        mvc.perform(get("/api/items/{id}", gloves.getId()))
            .andExpect(jsonPath("$.quantityOnHand").value(0));
    }

    @Test
    void duplicateSku_returns409() throws Exception {
        mvc.perform(post("/api/items")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    { "name": "Other gloves", "sku": "cln-001", "unit": "boxes",
                      "reorderThreshold": 2, "categoryId": %d }
                    """.formatted(cleaning.getId())))
            .andExpect(status().isConflict());
    }

    @Test
    void blankFields_return400_withFieldErrors() throws Exception {
        mvc.perform(post("/api/items")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    { "name": "", "sku": "", "unit": "", "reorderThreshold": 0, "categoryId": null }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors.name").value("Name is required"))
            .andExpect(jsonPath("$.errors.categoryId").value("Category is required"));
    }
}

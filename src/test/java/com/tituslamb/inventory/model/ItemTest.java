package com.tituslamb.inventory.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class ItemTest {

    private Item item;

    @BeforeEach
    void setUp() {
        Category category = new Category("Cleaning supplies");
        item = new Item("Gloves", "CLN-001", "boxes", 5, category);
    }

    @Test
    void applyChange_addsAndRemovesStock() {
        item.applyChange(10);
        item.applyChange(-3);
        assertThat(item.getQuantityOnHand()).isEqualTo(7);
    }

    @Test
    void applyChange_refusesToGoNegative_andLeavesQuantityUnchanged() {
        item.applyChange(4);

        assertThatThrownBy(() -> item.applyChange(-5))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Not enough stock");

        assertThat(item.getQuantityOnHand()).isEqualTo(4);
    }

    @Test
    void isLowStock_trueAtOrBelowThreshold() {
        item.applyChange(6);
        assertThat(item.isLowStock()).isFalse();

        item.applyChange(-1);     // now exactly 5 = threshold
        assertThat(item.isLowStock()).isTrue();
    }
}
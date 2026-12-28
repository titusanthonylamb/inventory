package com.tituslamb.inventory.service;

import com.tituslamb.inventory.exception.NotFoundException;
import com.tituslamb.inventory.model.*;
import com.tituslamb.inventory.repository.ItemRepository;
import com.tituslamb.inventory.repository.StockMovementRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StockServiceTest {

    @Mock ItemRepository items;
    @Mock StockMovementRepository movements;
    @InjectMocks StockService stockService;

    private Item item;

    @BeforeEach
    void setUp() {
        item = new Item("Gloves", "CLN-001", "boxes", 5, new Category("Cleaning"));
        item.applyChange(10);
    }

    @Test
    void used_recordsNegativeChange_andReducesStock() {
        when(items.findById(1L)).thenReturn(Optional.of(item));
        when(movements.save(any())).thenAnswer(call -> call.getArgument(0));

        StockMovement result = stockService.recordMovement(1L, MovementType.USED, 3, "Cleaning crew");

        assertThat(result.getQuantityChange()).isEqualTo(-3);
        assertThat(item.getQuantityOnHand()).isEqualTo(7);
    }

    @Test
    void zeroQuantity_isRejected_andNothingIsSaved() {
        when(items.findById(1L)).thenReturn(Optional.of(item));

        assertThatThrownBy(() -> stockService.recordMovement(1L, MovementType.RECEIVED, 0, null))
            .isInstanceOf(IllegalArgumentException.class);

        verify(movements, never()).save(any());
        assertThat(item.getQuantityOnHand()).isEqualTo(10);
    }

    @Test
    void missingItem_throwsNotFound() {
        when(items.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> stockService.recordMovement(99L, MovementType.RECEIVED, 5, null))
            .isInstanceOf(NotFoundException.class);
    }
}
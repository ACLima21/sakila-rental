package com.sakila.rental.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class InventoryResponse {
    private Integer filmId;
    private String title;
    private List<Integer> createdInventoryIds;
    private long totalStock;
    private long rentedStock;
    private long availableStock;
}

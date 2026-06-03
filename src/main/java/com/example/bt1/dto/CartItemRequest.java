package com.example.bt1.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CartItemRequest {

    @NotNull(message = "userId không được để trống")
    @NotBlank(message = "userId không được là chuỗi rỗng")
    private String userId;

    @NotNull(message = "productId không được để trống")
    @NotBlank(message = "productId không được là chuỗi rỗng")
    private String productId;

    @NotNull(message = "quantity không được để trống")
    @Min(value = 1, message = "quantity phải lớn hơn 0")
    private Integer quantity;
}

package com.pow.gun.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeaponRequest {
    
    @NotBlank(message = "Name is required")
    private String name;
    
    @NotNull(message = "Power is required")
    @Positive(message = "Power must be positive")
    private Double power;
}
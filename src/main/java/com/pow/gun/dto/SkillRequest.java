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
public class SkillRequest {
    
    @NotBlank(message = "Name is required")
    private String name;
    
    @NotNull(message = "Points is required")
    @Positive(message = "Points must be positive")
    private Double points;
    
    @NotNull(message = "Weapon ID is required")
    private Integer idW;
}
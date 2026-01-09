package com.pow.gun.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateWeaponIdRequest {
    
    @NotNull(message = "New weapon ID is required")
    private Integer newIdW;
}
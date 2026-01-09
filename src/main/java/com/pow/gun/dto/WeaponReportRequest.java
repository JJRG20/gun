package com.pow.gun.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeaponReportRequest {
    
    private Double minPower;
    private Double maxPower;
    private Integer minSkills;
    private Integer maxSkills;
}
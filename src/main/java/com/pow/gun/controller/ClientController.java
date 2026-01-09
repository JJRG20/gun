package com.pow.gun.controller;

import com.pow.gun.dto.WeaponResponse;
import com.pow.gun.dto.SkillResponse;
import com.pow.gun.dto.WeaponReportRequest;
//import com.pow.gun.dto.ApiResponse;
import com.pow.gun.service.WeaponService;
import com.pow.gun.service.SkillService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/client")
@PreAuthorize("hasAnyRole('client', 'admin')")
public class ClientController {
    
    @Autowired
    private WeaponService weaponService;
    
    @Autowired
    private SkillService skillService;
    
    // ==================== WEAPONS ====================
    
    @GetMapping("/weapons")
    public ResponseEntity<List<WeaponResponse>> getAllWeapons() {
        try {
            List<WeaponResponse> weapons = weaponService.getAllWeaponsForClient();
            return ResponseEntity.ok(weapons);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/weapons/{id}")
    public ResponseEntity<WeaponResponse> getWeaponById(@PathVariable Integer id) {
        try {
            WeaponResponse weapon = weaponService.getWeaponByIdForClient(id);
            return ResponseEntity.ok(weapon);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/weapons/report")
    public ResponseEntity<List<WeaponResponse>> generateWeaponReport(
            @RequestParam(required = false) Double minPower,
            @RequestParam(required = false) Double maxPower,
            @RequestParam(required = false) Integer minSkills,
            @RequestParam(required = false) Integer maxSkills) {
        try {
            WeaponReportRequest request = new WeaponReportRequest(minPower, maxPower, minSkills, maxSkills);
            List<WeaponResponse> weapons = weaponService.generateReport(request, false);
            return ResponseEntity.ok(weapons);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // ==================== SKILLS ====================
    
    @GetMapping("/skills")
    public ResponseEntity<List<SkillResponse>> getAllSkills() {
        try {
            List<SkillResponse> skills = skillService.getAllSkillsForClient();
            return ResponseEntity.ok(skills);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/skills/{id}")
    public ResponseEntity<SkillResponse> getSkillById(@PathVariable Integer id) {
        try {
            SkillResponse skill = skillService.getSkillByIdForClient(id);
            return ResponseEntity.ok(skill);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
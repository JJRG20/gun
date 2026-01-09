package com.pow.gun.controller;

import com.pow.gun.dto.*;
import com.pow.gun.service.WeaponService;
import com.pow.gun.service.SkillService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('admin')")
public class AdminController {
    
    @Autowired
    private WeaponService weaponService;
    
    @Autowired
    private SkillService skillService;
    
    // ==================== WEAPONS - VIEW ====================
    
    @GetMapping("/weapons")
    public ResponseEntity<List<WeaponResponse>> getAllWeapons() {
        try {
            List<WeaponResponse> weapons = weaponService.getAllWeaponsForAdmin();
            return ResponseEntity.ok(weapons);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/weapons/{id}")
    public ResponseEntity<WeaponResponse> getWeaponById(@PathVariable Integer id) {
        try {
            WeaponResponse weapon = weaponService.getWeaponByIdForAdmin(id);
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
            List<WeaponResponse> weapons = weaponService.generateReport(request, true);
            return ResponseEntity.ok(weapons);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // ==================== WEAPONS - CRUD ====================
    
    @PostMapping("/weapons")
    public ResponseEntity<ApiResponse> createWeapon(@Valid @RequestBody WeaponRequest request) {
        try {
            WeaponResponse weapon = weaponService.createWeapon(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse(true, "Weapon created successfully", weapon));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @PutMapping("/weapons/{id}")
    public ResponseEntity<ApiResponse> updateWeapon(@PathVariable Integer id, 
                                                     @Valid @RequestBody WeaponRequest request) {
        try {
            WeaponResponse weapon = weaponService.updateWeapon(id, request);
            return ResponseEntity.ok(new ApiResponse(true, "Weapon updated successfully", weapon));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @PatchMapping("/weapons/{id}/soft-delete")
    public ResponseEntity<ApiResponse> softDeleteWeapon(@PathVariable Integer id) {
        try {
            weaponService.softDeleteWeapon(id);
            return ResponseEntity.ok(new ApiResponse(true, "Weapon soft-deleted successfully (with skills)"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @PatchMapping("/weapons/{id}/restore")
    public ResponseEntity<ApiResponse> restoreWeapon(@PathVariable Integer id) {
        try {
            weaponService.restoreWeapon(id);
            return ResponseEntity.ok(new ApiResponse(true, "Weapon restored successfully (skills not restored)"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @DeleteMapping("/weapons/{id}")
    public ResponseEntity<ApiResponse> deleteWeaponPermanently(@PathVariable Integer id) {
        try {
            weaponService.deleteWeaponPermanently(id);
            return ResponseEntity.ok(new ApiResponse(true, "Weapon deleted permanently (with skills)"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    // ==================== SKILLS - VIEW ====================
    
    @GetMapping("/skills")
    public ResponseEntity<List<SkillResponse>> getAllSkills() {
        try {
            List<SkillResponse> skills = skillService.getAllSkillsForAdmin();
            return ResponseEntity.ok(skills);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/skills/{id}")
    public ResponseEntity<SkillResponse> getSkillById(@PathVariable Integer id) {
        try {
            SkillResponse skill = skillService.getSkillByIdForAdmin(id);
            return ResponseEntity.ok(skill);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    // ==================== SKILLS - CRUD ====================
    
    @PostMapping("/skills")
    public ResponseEntity<ApiResponse> createSkill(@Valid @RequestBody SkillRequest request) {
        try {
            SkillResponse skill = skillService.createSkill(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse(true, "Skill created successfully", skill));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @PutMapping("/skills/{id}")
    public ResponseEntity<ApiResponse> updateSkill(@PathVariable Integer id, 
                                                    @Valid @RequestBody UpdateSkillRequest request) {
        try {
            SkillResponse skill = skillService.updateSkillWithoutWeapon(id, request);
            return ResponseEntity.ok(new ApiResponse(true, "Skill updated successfully", skill));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @PatchMapping("/skills/{id}/weapon")
    public ResponseEntity<ApiResponse> updateSkillWeapon(@PathVariable Integer id, 
                                                          @Valid @RequestBody UpdateWeaponIdRequest request) {
        try {
            SkillResponse skill = skillService.updateWeaponId(id, request);
            return ResponseEntity.ok(new ApiResponse(true, "Skill weapon updated successfully", skill));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @PatchMapping("/skills/{id}/soft-delete")
    public ResponseEntity<ApiResponse> softDeleteSkill(@PathVariable Integer id) {
        try {
            skillService.softDeleteSkill(id);
            return ResponseEntity.ok(new ApiResponse(true, "Skill soft-deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @PatchMapping("/skills/{id}/restore")
    public ResponseEntity<ApiResponse> restoreSkill(@PathVariable Integer id) {
        try {
            skillService.restoreSkill(id);
            return ResponseEntity.ok(new ApiResponse(true, "Skill restored successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @DeleteMapping("/skills/{id}")
    public ResponseEntity<ApiResponse> deleteSkillPermanently(@PathVariable Integer id) {
        try {
            skillService.deleteSkillPermanently(id);
            return ResponseEntity.ok(new ApiResponse(true, "Skill deleted permanently"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
}
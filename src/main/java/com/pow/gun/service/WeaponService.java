package com.pow.gun.service;

import com.pow.gun.dto.WeaponRequest;
import com.pow.gun.dto.WeaponResponse;
import com.pow.gun.dto.SkillResponse;
import com.pow.gun.dto.WeaponReportRequest;
import com.pow.gun.entity.Weapon;
import com.pow.gun.entity.Skill;
import com.pow.gun.repository.WeaponRepository;
import com.pow.gun.repository.SkillRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class WeaponService {
    
    @Autowired
    private WeaponRepository weaponRepository;
    
    @Autowired
    private SkillRepository skillRepository;
    
    // Para clients: solo weapons no eliminadas
    public List<WeaponResponse> getAllWeaponsForClient() {
        return weaponRepository.findByDeletedAtIsNull().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    // Para admins: todas las weapons (incluyendo eliminadas)
    public List<WeaponResponse> getAllWeaponsForAdmin() {
        return weaponRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    public WeaponResponse getWeaponByIdForClient(Integer idW) {
        Weapon weapon = weaponRepository.findByIdWAndDeletedAtIsNull(idW)
                .orElseThrow(() -> new RuntimeException("Weapon not found or deleted"));
        return convertToResponse(weapon);
    }
    
    public WeaponResponse getWeaponByIdForAdmin(Integer idW) {
        Weapon weapon = weaponRepository.findById(idW)
                .orElseThrow(() -> new RuntimeException("Weapon not found"));
        return convertToResponse(weapon);
    }
    
    public WeaponResponse createWeapon(WeaponRequest request) {
        Weapon weapon = new Weapon();
        weapon.setName(request.getName());
        weapon.setPower(request.getPower());
        
        Weapon savedWeapon = weaponRepository.save(weapon);
        return convertToResponse(savedWeapon);
    }
    
    public WeaponResponse updateWeapon(Integer idW, WeaponRequest request) {
        Weapon weapon = weaponRepository.findById(idW)
                .orElseThrow(() -> new RuntimeException("Weapon not found"));
        
        weapon.setName(request.getName());
        weapon.setPower(request.getPower());
        
        Weapon updatedWeapon = weaponRepository.save(weapon);
        return convertToResponse(updatedWeapon);
    }
    
    @Transactional
    public void softDeleteWeapon(Integer idW) {
        Weapon weapon = weaponRepository.findById(idW)
                .orElseThrow(() -> new RuntimeException("Weapon not found"));
        
        LocalDateTime now = LocalDateTime.now();
        weapon.setDeletedAt(now);
        weaponRepository.save(weapon);
        
        // Soft delete en cascada para skills asociadas
        skillRepository.softDeleteByWeaponId(idW, now);
    }
    
    public void restoreWeapon(Integer idW) {
        Weapon weapon = weaponRepository.findById(idW)
                .orElseThrow(() -> new RuntimeException("Weapon not found"));
        
        weapon.setDeletedAt(null);
        weaponRepository.save(weapon);
        
        // Las skills NO se restauran automáticamente
    }
    
    @Transactional
    public void deleteWeaponPermanently(Integer idW) {
        Weapon weapon = weaponRepository.findById(idW)
                .orElseThrow(() -> new RuntimeException("Weapon not found"));
        
        // Eliminar skills asociadas primero
        skillRepository.deleteByWeaponId(idW);
        
        // Luego eliminar el weapon
        weaponRepository.delete(weapon);
    }
    
    // Reporte con filtros
    public List<WeaponResponse> generateReport(WeaponReportRequest request, boolean isAdmin) {
        List<Weapon> weapons;
        
        if (isAdmin) {
            weapons = weaponRepository.findByPowerRangeIncludingDeleted(
                request.getMinPower(), 
                request.getMaxPower()
            );
        } else {
            weapons = weaponRepository.findByPowerRange(
                request.getMinPower(), 
                request.getMaxPower()
            );
        }
        
        // Filtrar por cantidad de skills si se especifica
        if (request.getMinSkills() != null || request.getMaxSkills() != null) {
            weapons = weapons.stream()
                .filter(weapon -> {
                    long skillCount = skillRepository.countActiveSkillsByWeaponId(weapon.getIdW());
                    
                    boolean minCondition = request.getMinSkills() == null || skillCount >= request.getMinSkills();
                    boolean maxCondition = request.getMaxSkills() == null || skillCount <= request.getMaxSkills();
                    
                    return minCondition && maxCondition;
                })
                .collect(Collectors.toList());
        }
        
        return weapons.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    private WeaponResponse convertToResponse(Weapon weapon) {
        WeaponResponse response = new WeaponResponse();
        response.setIdW(weapon.getIdW());
        response.setName(weapon.getName());
        response.setPower(weapon.getPower());
        response.setCreatedAt(weapon.getCreatedAt());
        response.setUpdatedAt(weapon.getUpdatedAt());
        response.setDeletedAt(weapon.getDeletedAt());
        
        // Obtener skills asociadas
        List<Skill> skills = skillRepository.findByWeapon_IdW(weapon.getIdW());
        List<SkillResponse> skillResponses = skills.stream()
                .map(this::convertSkillToResponse)
                .collect(Collectors.toList());
        
        response.setSkills(skillResponses);
        
        return response;
    }
    
    private SkillResponse convertSkillToResponse(Skill skill) {
        SkillResponse response = new SkillResponse();
        response.setIdS(skill.getIdS());
        response.setName(skill.getName());
        response.setPoints(skill.getPoints());
        response.setIdW(skill.getWeapon().getIdW());
        response.setWeaponName(skill.getWeapon().getName());
        response.setCreatedAt(skill.getCreatedAt());
        response.setUpdatedAt(skill.getUpdatedAt());
        response.setDeletedAt(skill.getDeletedAt());
        return response;
    }
}
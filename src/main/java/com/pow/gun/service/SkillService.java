package com.pow.gun.service;

import com.pow.gun.dto.SkillRequest;
import com.pow.gun.dto.SkillResponse;
import com.pow.gun.dto.UpdateSkillRequest;
import com.pow.gun.dto.UpdateWeaponIdRequest;
import com.pow.gun.entity.Skill;
import com.pow.gun.entity.Weapon;
import com.pow.gun.repository.SkillRepository;
import com.pow.gun.repository.WeaponRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SkillService {
    
    @Autowired
    private SkillRepository skillRepository;
    
    @Autowired
    private WeaponRepository weaponRepository;
    
    // Para clients: solo skills no eliminadas
    public List<SkillResponse> getAllSkillsForClient() {
        return skillRepository.findByDeletedAtIsNull().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    // Para admins: todas las skills (incluyendo eliminadas)
    public List<SkillResponse> getAllSkillsForAdmin() {
        return skillRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    public SkillResponse getSkillByIdForClient(Integer idS) {
        Skill skill = skillRepository.findByIdSAndDeletedAtIsNull(idS)
                .orElseThrow(() -> new RuntimeException("Skill not found or deleted"));
        return convertToResponse(skill);
    }
    
    public SkillResponse getSkillByIdForAdmin(Integer idS) {
        Skill skill = skillRepository.findById(idS)
                .orElseThrow(() -> new RuntimeException("Skill not found"));
        return convertToResponse(skill);
    }
    
    public SkillResponse createSkill(SkillRequest request) {
        Weapon weapon = weaponRepository.findById(request.getIdW())
                .orElseThrow(() -> new RuntimeException("Weapon not found"));
        
        Skill skill = new Skill();
        skill.setName(request.getName());
        skill.setPoints(request.getPoints());
        skill.setWeapon(weapon);
        
        Skill savedSkill = skillRepository.save(skill);
        return convertToResponse(savedSkill);
    }
    
    public SkillResponse updateSkill(Integer idS, SkillRequest request) {
        Skill skill = skillRepository.findById(idS)
                .orElseThrow(() -> new RuntimeException("Skill not found"));
        
        Weapon weapon = weaponRepository.findById(request.getIdW())
                .orElseThrow(() -> new RuntimeException("Weapon not found"));
        
        skill.setName(request.getName());
        skill.setPoints(request.getPoints());
        skill.setWeapon(weapon);
        
        Skill updatedSkill = skillRepository.save(skill);
        return convertToResponse(updatedSkill);
    }
    
    public SkillResponse updateWeaponId(Integer idS, UpdateWeaponIdRequest request) {
        Skill skill = skillRepository.findById(idS)
                .orElseThrow(() -> new RuntimeException("Skill not found"));
        
        Weapon newWeapon = weaponRepository.findById(request.getNewIdW())
                .orElseThrow(() -> new RuntimeException("Weapon not found"));
        
        skill.setWeapon(newWeapon);
        
        Skill updatedSkill = skillRepository.save(skill);
        return convertToResponse(updatedSkill);
    }
    
    public void softDeleteSkill(Integer idS) {
        Skill skill = skillRepository.findById(idS)
                .orElseThrow(() -> new RuntimeException("Skill not found"));
        
        skill.setDeletedAt(LocalDateTime.now());
        skillRepository.save(skill);
    }
    
    public void restoreSkill(Integer idS) {
        Skill skill = skillRepository.findById(idS)
                .orElseThrow(() -> new RuntimeException("Skill not found"));
        
        skill.setDeletedAt(null);
        skillRepository.save(skill);
    }
    
    public void deleteSkillPermanently(Integer idS) {
        Skill skill = skillRepository.findById(idS)
                .orElseThrow(() -> new RuntimeException("Skill not found"));
        
        skillRepository.delete(skill);
    }

    // Método nuevo: actualizar skill SIN cambiar weapon
    public SkillResponse updateSkillWithoutWeapon(Integer idS, UpdateSkillRequest request) {
        Skill skill = skillRepository.findById(idS)
                .orElseThrow(() -> new RuntimeException("Skill not found"));
        
        skill.setName(request.getName());
        skill.setPoints(request.getPoints());
        // NO tocamos skill.setWeapon()
        
        Skill updatedSkill = skillRepository.save(skill);
        return convertToResponse(updatedSkill);
    }
    
    private SkillResponse convertToResponse(Skill skill) {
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
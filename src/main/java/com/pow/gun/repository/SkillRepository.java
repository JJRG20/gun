package com.pow.gun.repository;

import com.pow.gun.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Integer> {
    
    // Para clients: solo skills no eliminadas
    List<Skill> findByDeletedAtIsNull();
    
    Optional<Skill> findByIdSAndDeletedAtIsNull(Integer idS);
    
    // Para admins: todas las skills (incluso eliminadas)
    @Override
    List<Skill> findAll();
    
    @Override
    Optional<Skill> findById(Integer idS);
    
    // Skills por weapon (para clients)
    List<Skill> findByWeapon_IdWAndDeletedAtIsNull(Integer idW);
    
    // Skills por weapon (para admins, incluyendo eliminadas)
    List<Skill> findByWeapon_IdW(Integer idW);
    
    // Soft delete en cascada cuando se elimina un weapon
    @Modifying
    @Query("UPDATE Skill s SET s.deletedAt = :deletedAt WHERE s.weapon.idW = :idW AND s.deletedAt IS NULL")
    void softDeleteByWeaponId(@Param("idW") Integer idW, @Param("deletedAt") LocalDateTime deletedAt);
    
    // Eliminación permanente en cascada
    @Modifying
    @Query("DELETE FROM Skill s WHERE s.weapon.idW = :idW")
    void deleteByWeaponId(@Param("idW") Integer idW);
    
    // Contar skills no eliminadas de un weapon (para reportes)
    @Query("SELECT COUNT(s) FROM Skill s WHERE s.weapon.idW = :idW AND s.deletedAt IS NULL")
    long countActiveSkillsByWeaponId(@Param("idW") Integer idW);
}
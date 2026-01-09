package com.pow.gun.repository;

import com.pow.gun.entity.Weapon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface WeaponRepository extends JpaRepository<Weapon, Integer> {
    
    // Para clients: solo armas no eliminadas
    List<Weapon> findByDeletedAtIsNull();
    
    Optional<Weapon> findByIdWAndDeletedAtIsNull(Integer idW);
    
    // Para admins: todas las armas (incluso eliminadas)
    @Override
    List<Weapon> findAll();
    
    @Override
    Optional<Weapon> findById(Integer idW);
    
    // Reportes con filtros de power
    @Query("SELECT w FROM Weapon w WHERE w.deletedAt IS NULL " +
           "AND (:minPower IS NULL OR w.power >= :minPower) " +
           "AND (:maxPower IS NULL OR w.power <= :maxPower)")
    List<Weapon> findByPowerRange(@Param("minPower") Double minPower, 
                                   @Param("maxPower") Double maxPower);
    
    // Para admins: reportes incluyendo eliminados
    @Query("SELECT w FROM Weapon w WHERE " +
           "(:minPower IS NULL OR w.power >= :minPower) " +
           "AND (:maxPower IS NULL OR w.power <= :maxPower)")
    List<Weapon> findByPowerRangeIncludingDeleted(@Param("minPower") Double minPower, 
                                                    @Param("maxPower") Double maxPower);
}
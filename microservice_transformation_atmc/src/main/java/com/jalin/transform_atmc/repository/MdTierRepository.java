package com.jalin.transform_atmc.repository;

import com.jalin.transform_atmc.model.entity.MdTier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MdTierRepository extends JpaRepository<MdTier, Long> {

    // Ambil tier terbaru per (BANK, TIER_LEVEL) yang effective_date < NOW()
    @Query(value = "SELECT * " +
            "FROM (" +
            "   SELECT *, ROW_NUMBER() OVER (PARTITION BY BANK, TIER_LEVEL ORDER BY EFFECTIVE_DATE DESC) AS rn " +
            "   FROM MD_TIER " +
            "   WHERE EFFECTIVE_DATE < NOW()" +
            ") t " +
            "WHERE rn = 1",
            nativeQuery = true)
    List<MdTier> findAllCurrentTier();
}
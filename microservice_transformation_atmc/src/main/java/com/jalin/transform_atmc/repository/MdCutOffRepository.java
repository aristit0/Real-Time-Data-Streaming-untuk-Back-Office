package com.jalin.transform_atmc.repository;

import com.jalin.transform_atmc.model.entity.MdCutOff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MdCutOffRepository extends JpaRepository<MdCutOff, Long> {

    // Ambil cutoff aktif terbaru per BANK (effective_date < NOW())
    @Query(value = "SELECT * " +
            "FROM (" +
            "   SELECT *, ROW_NUMBER() OVER (PARTITION BY BANK ORDER BY EFFECTIVE_DATE DESC) AS rn " +
            "   FROM MD_CUT_OFF " +
            "   WHERE EFFECTIVE_DATE < NOW()" +
            ") t " +
            "WHERE rn = 1",
            nativeQuery = true)
    List<MdCutOff> findAllCurrentActive();
}
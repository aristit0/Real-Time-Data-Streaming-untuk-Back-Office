package com.jalin.transform_atmc.repository;

import com.jalin.transform_atmc.model.entity.Stakeholder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StakeholderRepository extends JpaRepository<Stakeholder, Long> {

    /**
     * Method untuk mencari stakeholder berdasarkan REN_ID (bukan STAKEHOLDER_CODE)
     * @param renId Kode REN (misal: "1704", "1805").
     * @return Stakeholder yang cocok, dibungkus dalam Optional.
     */
    Optional<Stakeholder> findByRenId(String renId);

    // Method lama Anda dipertahankan untuk kompatibilitas
    List<Stakeholder> findByStakeholderGroupId(Integer group);

    // Method lama Anda dipertahankan untuk kompatibilitas
    @Query(value = "SELECT * FROM STAKEHOLDER s WHERE s.STAKEHOLDER_CODE LIKE '1%'", nativeQuery = true)
    List<Stakeholder> findByStakeholderGroupIdIn();
}
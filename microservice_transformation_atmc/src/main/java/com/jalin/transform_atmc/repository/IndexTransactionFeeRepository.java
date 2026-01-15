package com.jalin.transform_atmc.repository;

import com.jalin.transform_atmc.model.entity.IndexTransactionFee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Date;

@Repository
public interface IndexTransactionFeeRepository extends JpaRepository<IndexTransactionFee, Long> {

    // Index untuk tanggal berjalan (matching date & range start/end)
    @Query(value = "SELECT * " +
            "FROM INDEX_TRANSACTION_FEE " +
            "WHERE BANK_CODE = :bankCode " +
            "  AND DATE(`DATE`) = :date " +
            "  AND DATE(`START_DATE`) <= :date " +
            "  AND DATE(`END_DATE`) >= :date " +
            "ORDER BY TIER_LEVEL DESC " +
            "LIMIT 1",
            nativeQuery = true)
    IndexTransactionFee findIndexToday(String bankCode, LocalDate date);

    // Ambil index terakhir di dalam range (pakai ORDER BY DATE DESC, TIER_LEVEL DESC)
    @Query(value = "SELECT * " +
            "FROM INDEX_TRANSACTION_FEE " +
            "WHERE BANK_CODE = :bank " +
            "  AND :date BETWEEN START_DATE AND END_DATE " +
            "ORDER BY DATE DESC, TIER_LEVEL DESC " +
            "LIMIT 1",
            nativeQuery = true)
    IndexTransactionFee findIndexLastData(String bank, Date date);

    // Cari index sebelumnya (dateTrx jatuh di dalam window start-end)
    @Query(value = "SELECT * " +
            "FROM INDEX_TRANSACTION_FEE " +
            "WHERE BANK_CODE = :bankCode " +
            "  AND (DATE(:dateTrx) BETWEEN DATE(START_DATE) AND DATE(END_DATE)) " +
            "ORDER BY TIER_LEVEL DESC " +
            "LIMIT 1",
            nativeQuery = true)
    IndexTransactionFee findPrevIndex(Date dateTrx, String bankCode);
}
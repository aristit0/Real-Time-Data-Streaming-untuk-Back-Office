package com.jalin.transform_atmc.repository;

import com.jalin.transform_atmc.model.entity.MdTrxCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MdTrxCategoryRepository extends JpaRepository<MdTrxCategory, Long> {
}


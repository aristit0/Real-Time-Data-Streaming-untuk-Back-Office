package com.jalin.transform_atmc.repository;

import com.jalin.transform_atmc.model.entity.Channel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChannelRepository extends JpaRepository<Channel, Long> { // Ganti Integer ke Long
}
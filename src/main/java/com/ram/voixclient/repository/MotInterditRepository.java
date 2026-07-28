package com.ram.voixclient.repository;

import com.ram.voixclient.entity.MotInterdit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MotInterditRepository extends JpaRepository<MotInterdit, Long> {
    boolean existsByMotIgnoreCase(String mot);
}

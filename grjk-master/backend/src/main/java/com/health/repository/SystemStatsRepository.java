package com.health.repository;

import com.health.entity.SystemStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SystemStatsRepository extends JpaRepository<SystemStats, Long> {
    
    Optional<SystemStats> findByStatDate(LocalDate statDate);
    
    List<SystemStats> findByStatDateBetweenOrderByStatDateDesc(LocalDate start, LocalDate end);
    
    List<SystemStats> findTop30ByOrderByStatDateDesc();
}

package com.health.repository;

import com.health.entity.MedicalCheckup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MedicalCheckupRepository extends JpaRepository<MedicalCheckup, Long> {
    
    List<MedicalCheckup> findByUserIdOrderByCheckupDateDesc(Long userId);
    
    List<MedicalCheckup> findByUserIdAndCheckupDateBetweenOrderByCheckupDateDesc(
        Long userId, LocalDate startDate, LocalDate endDate);
    
    Long countByCreatedAtAfter(LocalDateTime dateTime);
}

package com.health.repository;

import com.health.entity.ExerciseType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExerciseTypeRepository extends JpaRepository<ExerciseType, Long> {
    
    @Query("SELECT et FROM ExerciseType et WHERE LOWER(et.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<ExerciseType> searchByName(@Param("keyword") String keyword);
    
    List<ExerciseType> findByCategory(String category);
}
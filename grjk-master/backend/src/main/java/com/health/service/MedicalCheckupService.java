package com.health.service;

import com.health.entity.MedicalCheckup;
import com.health.repository.MedicalCheckupRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MedicalCheckupService {
    
    private final MedicalCheckupRepository checkupRepository;
    
    /**
     * 添加体检记录
     */
    @Transactional
    public MedicalCheckup addCheckup(MedicalCheckup checkup) {
        return checkupRepository.save(checkup);
    }
    
    /**
     * 获取用户所有体检记录
     */
    public List<MedicalCheckup> getUserCheckups(Long userId) {
        return checkupRepository.findByUserIdOrderByCheckupDateDesc(userId);
    }
    
    /**
     * 获取指定日期范围的体检记录
     */
    public List<MedicalCheckup> getUserCheckupsByDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        return checkupRepository.findByUserIdAndCheckupDateBetweenOrderByCheckupDateDesc(userId, startDate, endDate);
    }
    
    /**
     * 获取体检记录详情
     */
    public MedicalCheckup getCheckupById(Long id) {
        return checkupRepository.findById(id).orElse(null);
    }
    
    /**
     * 更新体检记录
     */
    @Transactional
    public MedicalCheckup updateCheckup(Long id, MedicalCheckup checkup) {
        MedicalCheckup existing = checkupRepository.findById(id).orElse(null);
        if (existing != null) {
            checkup.setId(id);
            checkup.setUserId(existing.getUserId());
            checkup.setCreatedAt(existing.getCreatedAt());
            return checkupRepository.save(checkup);
        }
        return null;
    }
    
    /**
     * 删除体检记录
     */
    @Transactional
    public void deleteCheckup(Long id) {
        checkupRepository.deleteById(id);
    }
    
    /**
     * 获取最新的体检记录
     */
    public MedicalCheckup getLatestCheckup(Long userId) {
        List<MedicalCheckup> checkups = checkupRepository.findByUserIdOrderByCheckupDateDesc(userId);
        return checkups.isEmpty() ? null : checkups.get(0);
    }
    
    /**
     * 分析体检指标是否正常
     */
    public Map<String, Object> analyzeCheckup(MedicalCheckup checkup) {
        Map<String, Object> analysis = new HashMap<>();
        
        // 血压分析
        if (checkup.getBloodPressureHigh() != null && checkup.getBloodPressureLow() != null) {
            String bpStatus = "正常";
            if (checkup.getBloodPressureHigh() >= 140 || checkup.getBloodPressureLow() >= 90) {
                bpStatus = "偏高";
            } else if (checkup.getBloodPressureHigh() < 90 || checkup.getBloodPressureLow() < 60) {
                bpStatus = "偏低";
            }
            analysis.put("bloodPressure", bpStatus);
        }
        
        // 血糖分析
        if (checkup.getBloodSugar() != null) {
            String bgStatus = "正常";
            if (checkup.getBloodSugar() >= 6.1) {
                bgStatus = "偏高";
            } else if (checkup.getBloodSugar() < 3.9) {
                bgStatus = "偏低";
            }
            analysis.put("bloodSugar", bgStatus);
        }
        
        // 胆固醇分析
        if (checkup.getCholesterol() != null) {
            String cholStatus = "正常";
            if (checkup.getCholesterol() >= 5.7) {
                cholStatus = "偏高";
            }
            analysis.put("cholesterol", cholStatus);
        }
        
        // 心率分析
        if (checkup.getHeartRate() != null) {
            String hrStatus = "正常";
            if (checkup.getHeartRate() > 100) {
                hrStatus = "偏快";
            } else if (checkup.getHeartRate() < 60) {
                hrStatus = "偏慢";
            }
            analysis.put("heartRate", hrStatus);
        }
        
        return analysis;
    }
}

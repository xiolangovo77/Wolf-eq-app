package com.ecnu.service.impl;

import com.ecnu.context.BaseContext;
import com.ecnu.mapper.EqGrowthRecordMapper;
import com.ecnu.model.dto.EqGrowthDateRangeDTO;
import com.ecnu.model.vo.EqAbilityRadarVO;
import com.ecnu.model.vo.EqTrendPointVO;
import com.ecnu.service.EqGrowthService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EqGrowthServiceImpl implements EqGrowthService {

    @Resource
    private EqGrowthRecordMapper eqGrowthRecordMapper;

    @Override
    public List<EqTrendPointVO> getTrend(EqGrowthDateRangeDTO dateRangeDTO) {
        LocalDateTime startTime = buildStartTime(dateRangeDTO);
        LocalDateTime endTime = buildEndTime(dateRangeDTO);
        return eqGrowthRecordMapper.listTrendByDateRange(BaseContext.getCurrentId(), startTime, endTime);
    }

    @Override
    public EqAbilityRadarVO getAbilityRadar(EqGrowthDateRangeDTO dateRangeDTO) {
        LocalDateTime startTime = buildStartTime(dateRangeDTO);
        LocalDateTime endTime = buildEndTime(dateRangeDTO);
        return eqGrowthRecordMapper.getAbilityRadarByDateRange(BaseContext.getCurrentId(), startTime, endTime);
    }

    private LocalDateTime buildStartTime(EqGrowthDateRangeDTO dateRangeDTO) {
        checkDateRange(dateRangeDTO);
        return dateRangeDTO.getStartDate().atStartOfDay();
    }

    private LocalDateTime buildEndTime(EqGrowthDateRangeDTO dateRangeDTO) {
        LocalDate endDate = dateRangeDTO.getEndDate();
        return endDate.plusDays(1).atStartOfDay();
    }

    private void checkDateRange(EqGrowthDateRangeDTO dateRangeDTO) {
        if (dateRangeDTO == null || dateRangeDTO.getStartDate() == null || dateRangeDTO.getEndDate() == null) {
            throw new RuntimeException("开始时间和结束时间不能为空");
        }
        if (dateRangeDTO.getStartDate().isAfter(dateRangeDTO.getEndDate())) {
            throw new RuntimeException("开始时间不能晚于结束时间");
        }
    }
}

package com.ecnu.service;

import com.ecnu.model.dto.EqGrowthDateRangeDTO;
import com.ecnu.model.vo.EqAbilityRadarVO;
import com.ecnu.model.vo.EqTrendPointVO;

import java.util.List;

public interface EqGrowthService {

    /**
     * 按天查询情商成长总分均值趋势
     */
    List<EqTrendPointVO> getTrend(EqGrowthDateRangeDTO dateRangeDTO);

    /**
     * 查询情商四维能力雷达图均值
     */
    EqAbilityRadarVO getAbilityRadar(EqGrowthDateRangeDTO dateRangeDTO);
}

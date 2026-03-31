package com.ecnu.mapper;

import com.ecnu.annotation.AutoFill;
import com.ecnu.model.entity.EqGrowthRecord;
import com.ecnu.model.vo.EqAbilityRadarVO;
import com.ecnu.model.vo.EqTrendPointVO;
import com.ecnu.model.enums.OperationType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface EqGrowthRecordMapper {

    /**
     * 插入数据
     */
    @AutoFill(OperationType.INSERT)
    void insert(EqGrowthRecord eqGrowthRecord);

    /**
     * 按天查询总分均值趋势
     */
    List<EqTrendPointVO> listTrendByDateRange(@Param("userId") Long userId,
                                              @Param("startTime") LocalDateTime startTime,
                                              @Param("endTime") LocalDateTime endTime);

    /**
     * 查询四维能力均值
     */
    EqAbilityRadarVO getAbilityRadarByDateRange(@Param("userId") Long userId,
                                                @Param("startTime") LocalDateTime startTime,
                                                @Param("endTime") LocalDateTime endTime);
}

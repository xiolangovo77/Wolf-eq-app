package com.ecnu.mapper;

import com.ecnu.annotation.AutoFill;
import com.ecnu.model.entity.EqGrowthRecord;
import com.ecnu.model.enums.OperationType;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EqGrowthRecordMapper {

    /**
     * 插入数据
     */
    @AutoFill(OperationType.INSERT)
    void insert(EqGrowthRecord eqGrowthRecord);
}

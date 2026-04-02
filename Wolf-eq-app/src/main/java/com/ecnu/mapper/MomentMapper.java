package com.ecnu.mapper;

import com.ecnu.annotation.AutoFill;
import com.ecnu.model.entity.Moment;
import com.ecnu.model.enums.OperationType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MomentMapper {

    List<Moment> listAll();

    List<Moment> listBySyncStatus(@Param("syncStatus") Integer syncStatus);

    Moment getById(Long id);

    @AutoFill(OperationType.INSERT)
    void insert(Moment moment);

    @AutoFill(OperationType.UPDATE)
    void update(Moment moment);

    void updateSyncStatusByIds(@Param("ids") List<Long> ids, @Param("syncStatus") Integer syncStatus);

    void deleteById(Long id);
}

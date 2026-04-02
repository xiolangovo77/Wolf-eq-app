package com.ecnu.mapper;

import com.ecnu.annotation.AutoFill;
import com.ecnu.model.entity.Moment;
import com.ecnu.model.enums.OperationType;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MomentMapper {

    List<Moment> listAll();

    Moment getById(Long id);

    @AutoFill(OperationType.INSERT)
    void insert(Moment moment);

    @AutoFill(OperationType.UPDATE)
    void update(Moment moment);

    void deleteById(Long id);
}

package com.ecnu.mapper;

import com.ecnu.model.entity.OpponentIdentity;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface OpponentIdentityMapper {

    /**
     * 查询全部未删除的对方身份字典数据
     */
    List<OpponentIdentity> listAll();
}

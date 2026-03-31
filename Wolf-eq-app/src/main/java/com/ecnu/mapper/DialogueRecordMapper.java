package com.ecnu.mapper;

import com.ecnu.annotation.AutoFill;
import com.ecnu.model.entity.DialogueRecord;
import com.ecnu.model.enums.OperationType;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface DialogueRecordMapper {

    @AutoFill(OperationType.INSERT)
    void insert(DialogueRecord dialogueRecord);

    void updateRecordIdByChatRoomId(Long recordId, Long chatRoomId);
}

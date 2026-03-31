package com.ecnu.service.impl;

import com.ecnu.constant.SandTableMessageRole;
import com.ecnu.context.BaseContext;
import com.ecnu.mapper.DialogueRecordMapper;
import com.ecnu.model.dto.SandTableUserMessage;
import com.ecnu.model.entity.DialogueRecord;
import com.ecnu.service.DialogueRecordService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
public class DialogueRecordServiceImpl implements DialogueRecordService {

    @Resource
    private DialogueRecordMapper dialogueRecordMapper;

    @Override
    public void insertUserMessage(SandTableUserMessage sandTableUserMessage) {
        DialogueRecord dialogueRecord = DialogueRecord.builder()
                .userId(BaseContext.getCurrentId())
                .role(SandTableMessageRole.USER)
                .build();
        BeanUtils.copyProperties(sandTableUserMessage, dialogueRecord);

        dialogueRecordMapper.insert(dialogueRecord);
    }
}

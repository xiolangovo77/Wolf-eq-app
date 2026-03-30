package com.ecnu.service;

import com.ecnu.advisor.MyLoggerAdvisor;
import com.ecnu.constant.DefaultValue;
import com.ecnu.constant.ModuleTypeConstants;
import com.ecnu.constant.PromptFileName;
import com.ecnu.context.BaseContext;
import com.ecnu.mapper.EqGrowthRecordMapper;
import com.ecnu.model.entity.EQCheckUpReport;
import com.ecnu.model.entity.EqGrowthRecord;
import com.ecnu.model.entity.SweepMines;
import com.ecnu.utils.PromptReaderUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class AiService {

    @Resource
    private EqGrowthRecordMapper eqGrowthRecordMapper;

    private ChatClient chatClient;

    public AiService(ChatModel dashscopeChatModel){

        chatClient=ChatClient.builder(dashscopeChatModel)
                .defaultAdvisors(new MyLoggerAdvisor())
                .build();
    }
    public EQCheckUpReport SweepMinesProject(SweepMines sweepMines){
        // 定义带变量的模板
        String template = PromptReaderUtil.readPromptFile(PromptFileName.SweepMines_PROMPT_TEMPLATE);

        // 创建模板对象
        PromptTemplate promptTemplate = new PromptTemplate(template);

        // 准备变量映射
        Map<String, Object> params = new HashMap<>();
        params.put("scenarioDescription", sweepMines.getScenarioDescription());
        params.put("opponentIdentity", sweepMines.getOpponentIdentity());
        params.put("relationship", sweepMines.getRelationship());
        params.put("opponentSay", sweepMines.getOpponentSay());
        params.put("selfSay", sweepMines.getSelfSay());

        // 填充模板
        String prompt = promptTemplate.render(params);

        EQCheckUpReport eqCheckUpReport = chatClient
                .prompt(prompt)
                .call()
                .entity(EQCheckUpReport.class);
        log.info("eqCheckUpReport:{}",eqCheckUpReport);

        // 获取情商体检报告
        EqGrowthRecord eqGrowthRecord = new EqGrowthRecord();
        BeanUtils.copyProperties(eqCheckUpReport,eqGrowthRecord);
        BeanUtils.copyProperties(sweepMines,eqGrowthRecord);

        // 获取用户id
        Long userId = BaseContext.getCurrentId();
        eqGrowthRecord.setUserId(userId);

        // 设置module_type
        eqGrowthRecord.setModuleType(ModuleTypeConstants.Sweep_Mines);

        // 设置scene_title
        eqGrowthRecord.setSceneTitle(DefaultValue.DEFAULT_SCENE_TITLE);

        // 保存情商体检报告
        eqGrowthRecordMapper.insert(eqGrowthRecord);

        return eqCheckUpReport;
    }


}

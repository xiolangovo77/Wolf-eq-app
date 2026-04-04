package com.ecnu.service;

import com.alibaba.nacos.common.utils.CollectionUtils;
import com.ecnu.advisor.MyLoggerAdvisor;
import com.ecnu.chatmemory.EQCoachChatMemory;
import com.ecnu.constant.ChatType;
import com.ecnu.constant.DefaultValue;
import com.ecnu.constant.ModuleTypeConstants;
import com.ecnu.constant.PromptFileName;
import com.ecnu.constant.SandTableMessageRole;
import com.ecnu.context.BaseContext;
import com.ecnu.manus.DateManus;
import com.ecnu.mapper.DialogueRecordMapper;
import com.ecnu.mapper.EqGrowthRecordMapper;
import com.ecnu.mapper.OpponentIdentityMapper;
import com.ecnu.model.dto.EQCoachDTO;
import com.ecnu.model.entity.*;
import com.ecnu.rag.EQAppRagCustomAdvisorFactory;
import com.ecnu.rag.QueryRewriter;
import com.ecnu.tools.ToolRegistration;
import com.ecnu.utils.PromptReaderUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.BeanUtils;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY;
import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_RETRIEVE_SIZE_KEY;

@Slf4j
@Service
public class AiService {

    @Resource
    private EqGrowthRecordMapper eqGrowthRecordMapper;

    @Resource
    private DialogueRecordMapper dialogueRecordMapper;

    private ChatClient chatClient;

    @Resource
    private OpponentIdentityMapper opponentIdentityMapper;

    @Resource
    private QueryRewriter queryRewriter;

    @Resource
    private VectorStore eqAppVectorStoreConfig;

    @Resource
    private EQCoachChatMemory eqCoachChatMemory;

    @Resource
    private ChatRoomService chatRoomService;

    @Resource
    private ToolCallback[] allTools;

    @Resource
    private ToolCallbackProvider toolCallbackProvider;

    @Resource
    private ChatModel dashScopeChatModel;

    // 检索不到翻译
    private static final String CANNOT_RETRIEVAL = "灵感由于太害羞，躲起来不见人了。换个词试试？";

    public AiService(ChatModel dashscopeChatModel){

        chatClient=ChatClient.builder(dashscopeChatModel)
                .defaultAdvisors(new MyLoggerAdvisor())
                .build();
    }
    public EQCheckUpReport SweepMinesProject(SweepMines sweepMines){
        // 定义带变量的模板
        String template = PromptReaderUtil.readPromptFile(PromptFileName.SWEEP_MINES_PROMPT_TEMPLATE);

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


    public SandTable randomizeCreateSandTable(Long chatRoomId) {
        // 设计ChatOption
        ChatOptions chatOptions = ChatOptions.builder()
                .temperature(0.9)
                .build();

        // 定义带变量的模板
        String template = PromptReaderUtil.readPromptFile(PromptFileName.RANDOMIZE_CREATE_SCENE_TITLE_PROMPT_TEMPLATE);

        // 创建模板对象
        PromptTemplate promptTemplate = new PromptTemplate(template);

        // 获取所有对方身份
        List<String> opponentIdentityList = opponentIdentityMapper.listAll().stream()
                .map(OpponentIdentity::getIdentity)
                .toList();

        // 随机获取一个对方身份
        String opponentIdentity = opponentIdentityList.get((int)(Math.random() * opponentIdentityList.size()));

        // 准备变量映射
        Map<String, Object> params = new HashMap<>();
        params.put("opponentIdentity", opponentIdentity);

        // 填充模板
        String prompt = promptTemplate.render(params);

        // 根据对方身份生成20个不同场景标题
        List<String> sceneTitleList = chatClient
                .prompt(prompt)
                .options(chatOptions)
                .call()
                .entity(new ParameterizedTypeReference<List<String>>() {});

        // 随机获取一个场景标题
        String sceneTitle = sceneTitleList.get((int)(Math.random() * sceneTitleList.size()));

        // 定义带变量的模板
        template = PromptReaderUtil.readPromptFile(PromptFileName.RANDOMIZE_CREATE_SAND_TABLE_PROMPT_TEMPLATE);

        // 创建模板对象
        promptTemplate = new PromptTemplate(template);

        // 变量映射
        params.put("sceneTitle", sceneTitle);

        // 填充模板
        prompt = promptTemplate.render(params);

        SandTable sandTable = chatClient
                .prompt(prompt)
                .options(chatOptions)
                .call()
                .entity(SandTable.class);
        log.info("SandTable:{}",sandTable);

        // 保存消息
        DialogueRecord dialogueRecord = DialogueRecord.builder()
                .chatRoomId(chatRoomId)
                .userId(BaseContext.getCurrentId())
                .roundNum(1)
                .role(SandTableMessageRole.NPC_AI)
                .content(sandTable.getOpponentSay())
                .npcEmotionScore(sandTable.getNpcEmotionScore())
                .build();

        dialogueRecordMapper.insert(dialogueRecord);
        return sandTable;
    }

    public SandTable customizeCreateSandTable(SandTable sandTable) {
        // 设计ChatOption
        ChatOptions chatOptions = ChatOptions.builder()
                .temperature(0.9)
                .build();

        // 定义带变量的模板
        String template = PromptReaderUtil.readPromptFile(PromptFileName.CUSTOMIZE_CREATE_SAND_TABLE_PROMPT_TEMPLATE);

        // 创建模板对象
        PromptTemplate promptTemplate = new PromptTemplate(template);

        // 准备变量映射
        Map<String, Object> params = new HashMap<>();
        if(StringUtils.isNoneBlank(sandTable.getOpponentIdentity())){
            params.put("opponentIdentity", sandTable.getOpponentIdentity());
        }else{
            throw new RuntimeException("对方身份不能为空");
        }
        if(StringUtils.isNoneBlank(sandTable.getRelationship())){
            params.put("relationship", sandTable.getRelationship());
        }else{
            throw new RuntimeException("关系不能为空");
        }
        if(StringUtils.isNoneBlank(sandTable.getScenarioDescription())){
            params.put("scenarioDescription", sandTable.getScenarioDescription());
        }else{
            throw new RuntimeException("场景描述不能为空");
        }

        // 填充模板
        String prompt = promptTemplate.render(params);

        SandTable aiSandTable = chatClient
                .prompt(prompt)
                .options(chatOptions)
                .call()
                .entity(SandTable.class);
        log.info("SandTable:{}",aiSandTable);

        // 保存消息
        DialogueRecord dialogueRecord = DialogueRecord.builder()
                .chatRoomId(sandTable.getChatRoomId())
                .userId(BaseContext.getCurrentId())
                .roundNum(1)
                .role(SandTableMessageRole.NPC_AI)
                .content(aiSandTable.getOpponentSay())
                .npcEmotionScore(aiSandTable.getNpcEmotionScore())
                .build();

        dialogueRecordMapper.insert(dialogueRecord);
        return aiSandTable;
    }

    public SandTableNPCAnswer sandTableChat(SandTableChat sandTableChat) {
        // 定义带变量的模板
        String template = PromptReaderUtil.readPromptFile(PromptFileName.SAND_TABLE_CHAT_PROMPT_TEMPLATE);

        // 创建模板对象
        PromptTemplate promptTemplate = new PromptTemplate(template);

        // 准备变量映射
        Map<String, Object> params = new HashMap<>();
        // 1. sceneTitle
        if (StringUtils.isNotBlank(sandTableChat.getSceneTitle())) {
            params.put("sceneTitle", sandTableChat.getSceneTitle());
        } else {
            throw new RuntimeException("场景标题不能为空");
        }

        // 2. scenarioDescription
        if (StringUtils.isNotBlank(sandTableChat.getScenarioDescription())) {
            params.put("scenarioDescription", sandTableChat.getScenarioDescription());
        } else {
            throw new RuntimeException("场景描述不能为空");
        }

        // 3. opponentIdentity
        if (StringUtils.isNotBlank(sandTableChat.getOpponentIdentity())) {
            params.put("opponentIdentity", sandTableChat.getOpponentIdentity());
        } else {
            throw new RuntimeException("对方身份不能为空");
        }

        // 4. relationship
        if (StringUtils.isNotBlank(sandTableChat.getRelationship())) {
            params.put("relationship", sandTableChat.getRelationship());
        } else {
            throw new RuntimeException("双方关系不能为空");
        }

        // 5. opponentSay
        if (StringUtils.isNotBlank(sandTableChat.getOpponentSay())) {
            params.put("opponentSay", sandTableChat.getOpponentSay());
        } else {
            throw new RuntimeException("对方开场白不能为空");
        }

        // 6. npcEmotionScore (Integer 类型，使用 != null 判断)
        if (sandTableChat.getNpcEmotionScore() != null) {
            params.put("npcEmotionScore", sandTableChat.getNpcEmotionScore());
        } else {
            throw new RuntimeException("NPC当前情绪值不能为空");
        }

        // 7. messages
        if (CollectionUtils.isNotEmpty(sandTableChat.getMessages())) {
            params.put("messages", sandTableChat.getMessages());
        } else {
            throw new RuntimeException("消息上下文不能为空");
        }

        // 填充模板
        String prompt = promptTemplate.render(params);

        SandTableNPCAnswer answer = chatClient
                .prompt(prompt)
                .call()
                .entity(SandTableNPCAnswer.class);
        log.info("SandTableNPCAnswer:{}",answer);

        // 保存消息
        DialogueRecord dialogueRecord = DialogueRecord.builder()
                .chatRoomId(sandTableChat.getChatRoomId())
                .userId(BaseContext.getCurrentId())
                .roundNum(answer.getMessage().getRoundNum())
                .role(answer.getMessage().getRole())
                .content(answer.getMessage().getContent())
                .npcEmotionScore(answer.getNpcEmotionScore())
                .build();

        dialogueRecordMapper.insert(dialogueRecord);

        return answer;
    }

    public EQCheckUpReport SandTableReport(SandTableChat sandTableChat) {
        // 定义带变量的模板
        String template = PromptReaderUtil.readPromptFile(PromptFileName.SAND_TABLE_EQ_CHECK_UP_PROMPT_TEMPLATE);

        // 创建模板对象
        PromptTemplate promptTemplate = new PromptTemplate(template);

        // 准备变量映射
        Map<String, Object> params = new HashMap<>();
        // 1. sceneTitle
        if (StringUtils.isNotBlank(sandTableChat.getSceneTitle())) {
            params.put("sceneTitle", sandTableChat.getSceneTitle());
        } else {
            throw new RuntimeException("场景标题不能为空");
        }

        // 2. scenarioDescription
        if (StringUtils.isNotBlank(sandTableChat.getScenarioDescription())) {
            params.put("scenarioDescription", sandTableChat.getScenarioDescription());
        } else {
            throw new RuntimeException("场景描述不能为空");
        }

        // 3. opponentIdentity
        if (StringUtils.isNotBlank(sandTableChat.getOpponentIdentity())) {
            params.put("opponentIdentity", sandTableChat.getOpponentIdentity());
        } else {
            throw new RuntimeException("对方身份不能为空");
        }

        // 4. relationship
        if (StringUtils.isNotBlank(sandTableChat.getRelationship())) {
            params.put("relationship", sandTableChat.getRelationship());
        } else {
            throw new RuntimeException("双方关系不能为空");
        }

        // 5. opponentSay
        if (StringUtils.isNotBlank(sandTableChat.getOpponentSay())) {
            params.put("opponentSay", sandTableChat.getOpponentSay());
        } else {
            throw new RuntimeException("对方开场白不能为空");
        }

        // 6. npcEmotionScore (Integer 类型，使用 != null 判断)
        if (sandTableChat.getNpcEmotionScore() != null) {
            params.put("npcEmotionScore", sandTableChat.getNpcEmotionScore());
        } else {
            throw new RuntimeException("NPC当前情绪值不能为空");
        }
        // 7. messages
        if (CollectionUtils.isNotEmpty(sandTableChat.getMessages())) {
            params.put("messages", sandTableChat.getMessages());
        } else {
            throw new RuntimeException("消息上下文不能为空");
        }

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
        BeanUtils.copyProperties(sandTableChat,eqGrowthRecord);

        // 获取用户id
        Long userId = BaseContext.getCurrentId();
        eqGrowthRecord.setUserId(userId);

        // 设置module_type
        eqGrowthRecord.setModuleType(ModuleTypeConstants.SANDBOX_DRILL);

        // 设置scene_title
        eqGrowthRecord.setSceneTitle(sandTableChat.getSceneTitle());

        // 保存情商体检报告
        eqGrowthRecordMapper.insert(eqGrowthRecord);

        // 获取情商报告id
        Long eqGrowthRecordId = eqGrowthRecord.getId();

        // 根据聊天室id更新对话记录的情商报告id
        dialogueRecordMapper.updateRecordIdByChatRoomId(eqGrowthRecordId,sandTableChat.getChatRoomId());

        return eqCheckUpReport;
    }

    public List<String> momentsProxyProject(String userMessage) {

        if(StringUtils.isBlank(userMessage)){
            throw new RuntimeException("输入不能为空！");
        }

        // 读取检索提示词
        String prompt = PromptReaderUtil.readPromptFile(PromptFileName.MOMENTS_PROXY_RETRIEVAL_PROMPT_TEMPLATE);

        String rewriteQuery = queryRewriter.doQueryRewrite(userMessage);
        List<String> retrievalList = chatClient
                .prompt()
                .system(prompt)
                .user("用户问题：" + rewriteQuery + "\n"
                        + "注意：需要保留该问题用于理解语境，但本步骤禁止按问题筛选，"
                        + "必须完整返回context中检索到的所有文案原文。")
                // 自定义文档检索
                .advisors(EQAppRagCustomAdvisorFactory.createLoveAppRagCustomAdvisor(eqAppVectorStoreConfig))
                .call()
                .entity(new ParameterizedTypeReference<List<String>>() {});
        log.info("retrievalList:{}",retrievalList);

        if(retrievalList == null || retrievalList.isEmpty() || retrievalList.getFirst().equals(CANNOT_RETRIEVAL)){
            return retrievalList;
        }

        // 读取生成提示词
        String template = PromptReaderUtil.readPromptFile(PromptFileName.MOMENTS_PROXY_GENERATION_PROMPT_TEMPLATE);

        // 创建模板对象
        PromptTemplate promptTemplate = new PromptTemplate(template);

        // 准备变量映射
        Map<String, Object> params = new HashMap<>();
        params.put("retrievalList", retrievalList.toString());
        params.put("userMessage", rewriteQuery);

        // 填充模板
        prompt = promptTemplate.render(params);

        List<String> generationList = chatClient
                .prompt(prompt)
                .call()
                .entity(new ParameterizedTypeReference<List<String>>() {});

        return generationList;
    }

    public String EqCoachProject(EQCoachDTO eqCoachDTO) {
        if(StringUtils.isBlank(eqCoachDTO.getContent())){
            throw new RuntimeException("输入不能为空！");
        }

        // 读取系统提示词
        String systemPrompt = PromptReaderUtil.readPromptFile(PromptFileName.EQ_COACH_PROJECT_PROMPT_TEMPLATE);

        String content = chatClient
                .prompt()
                .system(systemPrompt)
                .advisors(new MessageChatMemoryAdvisor(eqCoachChatMemory))
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, eqCoachDTO.getConversationId())
                                .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .user(eqCoachDTO.getContent())
                .tools(allTools)
                .call()
                .content();
        log.info("content:{}",content);
        if (StringUtils.isNotBlank(eqCoachDTO.getConversationId())) {
            chatRoomService.updateLastMessageTime(BaseContext.getCurrentId(), ChatType.EQ_COACH,
                    eqCoachDTO.getConversationId().trim());
        }
        return content;
    }

    /**
     * 约会特工
     */
    public String DateManusProject(String userMessage) {
        DateManus dateManus = new DateManus(allTools, dashScopeChatModel, toolCallbackProvider);
        return dateManus.run(userMessage);
    }

    /**
     * 约会特工（流式）
     */
    public Flux<String> DateManusProjectStream(String userMessage) {
        DateManus dateManus = new DateManus(allTools, dashScopeChatModel, toolCallbackProvider);
        return dateManus.runStream(userMessage);
    }
}

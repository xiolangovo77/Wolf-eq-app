package com.ecnu.manus;

import com.ecnu.model.enums.AgentState;
import io.micrometer.common.util.StringUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.messages.UserMessage;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 抽象基础代理类，用于管理代理状态和执行流程。
 *
 * 提供状态转换、内存管理和基于步骤的执行循环的基础功能。
 * 子类必须实现step方法。
 */
@Slf4j
@Data
public abstract class BaseAgent {
    // 姓名
    private String name;

    // 状态
    private AgentState status = AgentState.IDLE;

    // 消息列表
    private List<Message> messageList = new ArrayList<>();

    // LLM
    private ChatClient chatClient;

    // step
    private int currentStep = 0;
    private int maxStep = 10;

    // 提示词
    private String systemPrompt;
    private String nextStepPrompt;

    // 堵塞门槛
    private int duplicateThreshold = 2;

    // 结果列表
    List<String> resultList=new ArrayList<>();

    /**
     * 运行代理
     *
     * @param userPrompt 用户提示词
     * @return 执行结果
     */
    public String run(String userPrompt){
        // 异常判断
        if(status != AgentState.IDLE){
            throw new RuntimeException("Agent不能运行，原因：当前状态不允许运行：{}"+ status);
        }
        if(StringUtils.isBlank(userPrompt)){
            throw new RuntimeException("Agent不能运行，原因：用户输入为空");
        }
        // 更改状态
        status = AgentState.RUNNING;
        // 记录消息上下文
        messageList.add(new UserMessage(userPrompt));
        try{
            Integer result_size = 0;
            for(int i=0;i<maxStep&&status!=AgentState.FINISHED;i++){
                int stepNumber=i+1;
                currentStep = stepNumber;
                log.info("执行步骤：{}/{}",stepNumber,maxStep);
                step();
                if(result_size != resultList.size()){
                    result_size = resultList.size();
                    String stepResult = resultList.getLast();
                    log.info("本轮的思考结果：{}",stepResult);
                }
                if(isStuck()){
                    handleStuckState();
                }
            }
            if(currentStep==maxStep){
                resultList.add("嗷呜... 本狼已经围着这个问题转了 " + maxStep + " 圈，脑容量见底啦！要不你换个简单点的问题喂我？🐺");
            }
            return String.join("\n",resultList);
        }catch (Exception e){
            status = AgentState.ERROR;
            log.error("Agent执行异常",e);
            return "嗷呜... 本狼的 CPU 刚刚干烧了，能换个姿势再问一次吗？";
        }finally {
            cleanup();
        }
    }

    /**
     * 流式运行代理，分阶段推送每个 stepResult
     *
     * @param userPrompt 用户提示词
     * @return 每个步骤结果的 Flux 流
     */
    public Flux<String> runStream(String userPrompt) {
        if (status != AgentState.IDLE) {
            return Flux.error(new RuntimeException("Agent不能运行，原因：当前状态不允许运行：" + status));
        }
        if (StringUtils.isBlank(userPrompt)) {
            return Flux.error(new RuntimeException("Agent不能运行，原因：用户输入为空"));
        }

        Sinks.Many<String> sink = Sinks.many().unicast().onBackpressureBuffer();

        CompletableFuture.runAsync(() -> {
            status = AgentState.RUNNING;
            messageList.add(new UserMessage(userPrompt));
            try {
                int resultSize = 0;
                for (int i = 0; i < maxStep && status != AgentState.FINISHED; i++) {
                    int stepNumber = i + 1;
                    currentStep = stepNumber;
                    log.info("执行步骤：{}/{}", stepNumber, maxStep);
                    step();
                    if (resultSize != resultList.size()) {
                        resultSize = resultList.size();
                        String stepResult = resultList.getLast();
                        log.info("本轮的思考结果：{}", stepResult);
                        sink.tryEmitNext(stepResult);
                    }
                    if (isStuck()) {
                        handleStuckState();
                    }
                }
                if (currentStep == maxStep) {
                    sink.tryEmitNext("嗷呜... 本狼已经围着这个问题转了 " + maxStep + " 圈，脑容量见底啦！要不你换个简单点的问题喂我？🐺");
                }
                sink.tryEmitComplete();
            } catch (Exception e) {
                status = AgentState.ERROR;
                log.error("Agent执行异常", e);
                sink.tryEmitNext("嗷呜... 本狼的 CPU 刚刚干烧了，能换个姿势再问一次吗？");
                sink.tryEmitComplete();
            } finally {
                cleanup();
            }
        });

        return sink.asFlux();
    }

    /**
     * 处理陷入循环的状态
     */
    private void handleStuckState() {
        String stuckPrompt = "观察到重复响应。考虑新策略，避免重复已尝试过的无效路径。";
        this.nextStepPrompt = stuckPrompt + "\n" + (this.nextStepPrompt != null ? this.nextStepPrompt : "");
        log.info("Agent 检测到堵塞，增加提示词: {}" , stuckPrompt);
    }


    /**
     * 检查代理是否陷入循环
     *
     * @return 是否陷入循环
     */
    private boolean isStuck() {
        List<Message> messageList = this.getMessageList();
        if(messageList.size()<=duplicateThreshold){
            return false;
        }
        Message lastMessage = messageList.getLast();
        if(lastMessage.getText() == null || lastMessage.getText().isEmpty()){
            return false;
        }
        // 记录重复内容出现的次数
        int duplicateCount = 0;
        for(int i=messageList.size()-2;i>=0;i--){
            Message message = messageList.get(i);
            if(message.getMessageType().equals(MessageType.ASSISTANT) &&
                    message.getText().equals(lastMessage.getText())){
                duplicateCount++;
            }
        }
        return duplicateCount>=duplicateThreshold;
    }

    /**
     * 执行单个步骤
     *
     * @return 步骤执行结果
     */
    public abstract String step();

    /**
     * 清理资源
     */
    protected void cleanup(){};
}

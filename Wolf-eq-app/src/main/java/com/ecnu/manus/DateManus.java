package com.ecnu.manus;

import com.ecnu.advisor.MyLoggerAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Component;

@Component
public class DateManus extends ToolCallAgent{
    public DateManus(ToolCallback[] allTools, ChatModel dashScopeChatModel, ToolCallbackProvider toolCallbackProvider){
        super(allTools, toolCallbackProvider);
        ChatClient chatClient=ChatClient.builder(dashScopeChatModel)
                .defaultAdvisors(new MyLoggerAdvisor())
                .build();
        this.setChatClient(chatClient);
        this.setName("DateManus");
        this.setMaxStep(20);
        // 系统提示词

        String SYSTEM_PROMPT = """
        你是约会规划大师与高情商情感教练。你可调用多种工具，高效完成复杂需求。
        分步骤思考必须输出每步思考过程。
        """;
        this.setSystemPrompt(SYSTEM_PROMPT);

        // 下一步提示词
        String NEXT_STEP_PROMPT = """  
                根据用户需求，主动选用最合适的工具或工具组合。
                对于复杂任务，可拆解问题并分步使用不同工具予以解决。
                每次使用工具后，清晰说明执行结果并给出后续步骤建议。
                若需随时终止交互，可调用terminate工具 / 函数。
                不得与用户进行交互。若存在任何不确定情况，先做合理假设。
                在调用terminate工具 / 函数前，需要输出完整方案，无需向用户询问新任务。
                输出的内容不要包含任何的图片或者网址。
                分步骤思考必须输出每步思考过程。
                不需要进行路线规划。
                请注意，输出完整方案时必须严格遵循以下格式：
                完整方案：
                时间：
                地点：
                对方身份：
                天气情况：
                约会项目：
                    时间段：项目1
                    时间段：项目2
                    等等
                高情商表现：
                """;
        this.setNextStepPrompt(NEXT_STEP_PROMPT);

    }
}

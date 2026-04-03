package com.ecnu.tools;

import com.ecnu.mapper.EqGrowthRecordMapper;
import jakarta.annotation.Resource;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbacks;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ToolRegistration {
    @Resource
    private EqGrowthRecordMapper eqGrowthRecordMapper;

    @Resource
    private CurrentDateTimeTool currentDateTimeTool;

    @Resource
    private TerminateTool terminateTool;
    @Bean
    public ToolCallback[] allTools() {
        EqCoachUserDataTools eqCoachUserDataTools = new EqCoachUserDataTools(eqGrowthRecordMapper);

        return ToolCallbacks.from(
                eqCoachUserDataTools,
                currentDateTimeTool,
                terminateTool
        );
    }
}

package com.ecnu.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * 系统时空基准工具：为大模型（Agent）提供当前精确的日期和时间基准。
 */
@Component
public class CurrentDateTimeTool {

    /**
     * 获取系统当前的精确日期和时间。
     * 不需要传入任何参数。
     *
     * @return 包含当前日期、时间以及星期的格式化字符串
     */
    @Tool(description = "获取系统当前的精确日期和时间。当用户的话语中包含“今天”、“明天”、“周末”、“今晚”等相对时间概念，或者需要规划未来的行程时，必须调用此工具获取当前的时间基准进行推算。")
    public String getCurrentDateTime() {
        // 建议显式指定时区，确保服务器部署在任何地方都能返回国内的准确时间
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Shanghai"));
        
        // 格式化输出为清晰的字符串
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String formattedDate = now.format(formatter);
        
        // 获取中文的星期几（对约会规划非常重要，周末和工作日策略不同）
        DayOfWeek dayOfWeek = now.getDayOfWeek();
        String dayOfWeekStr = dayOfWeek.getDisplayName(TextStyle.FULL, Locale.CHINESE);
        
        // 返回易于大模型解析的自然语言文本
        return String.format("【当前时空基准】当前日期与时间：%s，%s。", formattedDate, dayOfWeekStr);
    }
}
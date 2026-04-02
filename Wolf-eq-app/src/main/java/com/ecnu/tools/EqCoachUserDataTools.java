package com.ecnu.tools;

import com.ecnu.context.BaseContext;
import com.ecnu.mapper.EqGrowthRecordMapper;
import com.ecnu.model.vo.EqAbilityRadarVO;
import com.ecnu.model.vo.EqTrendPointVO;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * 情商教练侧工具：基于成长记录表为模型提供可引用的数据摘要。
 */
@Component
public class EqCoachUserDataTools {

    private static final int DEFAULT_RECENT_DAYS = 30;

    private EqGrowthRecordMapper eqGrowthRecordMapper;

    public EqCoachUserDataTools(EqGrowthRecordMapper eqGrowthRecordMapper) {
        this.eqGrowthRecordMapper = eqGrowthRecordMapper;
    }

    /**
     * 查询当前用户在时间范围内的情商成长摘要：总分按日趋势要点 + 四维均值。
     *
     * @param days       最近 N 天（含今天）；若为正整数则优先生效，忽略起止日期
     * @param startDate  开始日期 yyyy-MM-dd
     * @param endDate    结束日期 yyyy-MM-dd（含当天）
     */
    @Tool(description = "查询当前登录用户在指定时间范围内的情商成长摘要，包含总分按日趋势要点与四维能力均值，供分析能力变化。用户未登录时无法查询。")
    public String getEqGrowthSummary(
            @ToolParam(description = "最近多少天（含今天），正整数时优先生效并忽略起止日期；可留空", required = false) Integer days,
            @ToolParam(description = "开始日期 yyyy-MM-dd；与结束日期成对使用", required = false) String startDate,
            @ToolParam(description = "结束日期 yyyy-MM-dd（含当天）；与开始日期成对使用", required = false) String endDate) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            return "当前无登录用户上下文，无法查询成长数据。";
        }

        LocalDate rangeStart;
        LocalDate rangeEnd;
        if (days != null && days > 0) {
            rangeEnd = LocalDate.now();
            rangeStart = rangeEnd.minusDays(days - 1L);
        } else if (StringUtils.isNotBlank(startDate) && StringUtils.isNotBlank(endDate)) {
            try {
                rangeStart = LocalDate.parse(startDate.trim());
                rangeEnd = LocalDate.parse(endDate.trim());
            } catch (DateTimeParseException e) {
                return "日期格式无效，请使用 yyyy-MM-dd。";
            }
            if (rangeStart.isAfter(rangeEnd)) {
                return "开始日期不能晚于结束日期。";
            }
        } else {
            rangeEnd = LocalDate.now();
            rangeStart = rangeEnd.minusDays(DEFAULT_RECENT_DAYS - 1L);
        }

        LocalDateTime startTime = rangeStart.atStartOfDay();
        LocalDateTime endTime = rangeEnd.plusDays(1).atStartOfDay();

        EqAbilityRadarVO radar = eqGrowthRecordMapper.getAbilityRadarByDateRange(userId, startTime, endTime);
        List<EqTrendPointVO> trend = eqGrowthRecordMapper.listTrendByDateRange(userId, startTime, endTime);

        StringBuilder sb = new StringBuilder();
        sb.append("【情商成长摘要】范围：").append(rangeStart).append(" ~ ").append(rangeEnd).append('\n');

        if (radar == null
                || (isZero(radar.getScoreSelfAwareness())
                && isZero(radar.getScoreSelfManagement())
                && isZero(radar.getScoreSocialAwareness())
                && isZero(radar.getScoreRelationManagement()))) {
            sb.append("【四维均值】该时间段内无有效成长记录或样本不足。\n");
        } else {
            sb.append("【四维均值】自我认知 ").append(fmt(radar.getScoreSelfAwareness()))
                    .append("；自我管理 ").append(fmt(radar.getScoreSelfManagement()))
                    .append("；社会认知 ").append(fmt(radar.getScoreSocialAwareness()))
                    .append("；关系管理 ").append(fmt(radar.getScoreRelationManagement()))
                    .append('\n');
        }

        if (trend == null || trend.isEmpty()) {
            sb.append("【总分趋势】该时间段内无按日统计记录（可能无体检记录或均落在同一天外）。");
            return sb.toString().trim();
        }

        sb.append("【总分趋势】统计日数 ").append(trend.size()).append("；");
        sb.append(describeTrend(trend));
        return sb.toString().trim();
    }

    private static boolean isZero(BigDecimal v) {
        return v == null || v.compareTo(BigDecimal.ZERO) == 0;
    }

    private static String fmt(BigDecimal v) {
        if (v == null) {
            return "-";
        }
        return v.setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    /**
     * 压缩描述：首尾日均分、区间内最高/最低、简单走向。
     */
    private static String describeTrend(List<EqTrendPointVO> trend) {
        BigDecimal first = trend.getFirst().getTotalScore();
        BigDecimal last = trend.getLast().getTotalScore();
        BigDecimal min = first;
        BigDecimal max = first;
        LocalDate minDay = trend.getFirst().getDate();
        LocalDate maxDay = trend.getFirst().getDate();
        for (EqTrendPointVO p : trend) {
            BigDecimal s = p.getTotalScore();
            if (s == null) {
                continue;
            }
            if (s.compareTo(min) < 0) {
                min = s;
                minDay = p.getDate();
            }
            if (s.compareTo(max) > 0) {
                max = s;
                maxDay = p.getDate();
            }
        }
        StringBuilder t = new StringBuilder();
        t.append("首日均值 ").append(fmt(first)).append("，末日均值 ").append(fmt(last)).append("；");
        t.append("区间最低 ").append(fmt(min)).append("（").append(minDay).append("），最高 ")
                .append(fmt(max)).append("（").append(maxDay).append("）。");
        if (first != null && last != null && trend.size() >= 2) {
            int cmp = last.compareTo(first);
            if (cmp > 0) {
                t.append("整体较期初上升。");
            } else if (cmp < 0) {
                t.append("整体较期初下降。");
            } else {
                t.append("首尾均值持平。");
            }
        } else if (trend.size() == 1) {
            t.append("仅单日有记录。");
        }
        return t.toString();
    }
}

package com.ecnu.controller.user;

import com.ecnu.model.dto.EqGrowthDateRangeDTO;
import com.ecnu.model.vo.EqAbilityRadarVO;
import com.ecnu.model.vo.EqTrendPointVO;
import com.ecnu.result.Result;
import com.ecnu.service.EqGrowthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/user/eq/growth")
@Slf4j
@Tag(name = "C端情商成长分析接口")
public class EqGrowthController {

    @Resource
    private EqGrowthService eqGrowthService;

    /**
     * 情商心电图（趋势折线图）
     */
    @PostMapping("/trend")
    @Operation(summary = "情商心电图（趋势折线图）")
    public Result<List<EqTrendPointVO>> trend(@RequestBody EqGrowthDateRangeDTO dateRangeDTO) {
        log.info("查询情商趋势：{}", dateRangeDTO);
        List<EqTrendPointVO> trend = eqGrowthService.getTrend(dateRangeDTO);
        return Result.success(trend);
    }

    /**
     * 四维能力雷达（长期均值）
     */
    @PostMapping("/radar")
    @Operation(summary = "四维能力雷达（长期均值）")
    public Result<EqAbilityRadarVO> radar(@RequestBody EqGrowthDateRangeDTO dateRangeDTO) {
        log.info("查询四维能力雷达：{}", dateRangeDTO);
        EqAbilityRadarVO radar = eqGrowthService.getAbilityRadar(dateRangeDTO);
        return Result.success(radar);
    }
}

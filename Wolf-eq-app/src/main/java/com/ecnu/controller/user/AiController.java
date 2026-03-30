package com.ecnu.controller.user;

import com.ecnu.model.entity.EQCheckUpReport;
import com.ecnu.model.entity.SweepMines;
import com.ecnu.result.Result;
import com.ecnu.service.AiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user/ai")
@Slf4j
@Tag(name = "C端AI相关接口")
public class AiController {

    @Resource
    private AiService aiService;

    /**
     * 扫地雷
     */
    @PostMapping("/sweepmines")
    @Operation(summary = "扫地雷")
    public Result<EQCheckUpReport> sweepMines(@RequestBody SweepMines sweepMines) {
        log.info("sweepMines:{}", sweepMines);
        EQCheckUpReport eqCheckUpReport = aiService.SweepMinesProject(sweepMines);
        return Result.success(eqCheckUpReport);
    }
}

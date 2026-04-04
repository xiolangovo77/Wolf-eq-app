package com.ecnu.controller.user;

import com.ecnu.model.dto.EQCoachDTO;
import com.ecnu.model.dto.MomentsProxyDTO;
import com.ecnu.model.dto.SandTableUserMessage;
import com.ecnu.model.entity.*;
import com.ecnu.result.Result;
import com.ecnu.service.AiService;
import com.ecnu.service.DialogueRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
@RequestMapping("/user/ai")
@Slf4j
@Tag(name = "C端AI相关接口")
public class AiController {

    @Resource
    private AiService aiService;

    @Resource
    private DialogueRecordService dialogueRecordService;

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

    /**
     * 随机创建沙盘
     */
    @GetMapping("/sandtable/randomize")
    @Operation(summary = "随机创建沙盘")
    public Result<SandTable> randomizeCreateSandTable(Long chatRoomId) {
        log.info("randomizeCreateSandTable");
        SandTable aiSandTable = aiService.randomizeCreateSandTable(chatRoomId);
        return Result.success(aiSandTable);
    }

    /**
     * 定制化创建沙盘
     */
    @PostMapping("/sandtable/customize")
    @Operation(summary = "定制化创建沙盘")
    public Result<SandTable> customizeCreateSandTable(@RequestBody SandTable sandTable) {
        log.info("customizeCreateSandTable:{}", sandTable);
        SandTable aiSandTable = aiService.customizeCreateSandTable(sandTable);
        return Result.success(aiSandTable);
    }

    /**
     * 沙盘聊天
     */
    @PostMapping("/sandtable/chat/ai")
    @Operation(summary = "沙盘AI聊天")
    public Result<SandTableNPCAnswer> sandTableChatAI(@RequestBody SandTableChat sandTableChat) {
        log.info("sandTableChat:{}", sandTableChat);
        SandTableNPCAnswer sandTableNPCAnswer = aiService.sandTableChat(sandTableChat);
        return Result.success(sandTableNPCAnswer);
    }

    /**
     * 沙盘情商报告
     */
    @PostMapping("/sandtable/report")
    @Operation(summary = "沙盘情商报告")
    public Result<EQCheckUpReport> sandTableReport(@RequestBody SandTableChat sandTableChat){
        log.info("sandTableReport:{}", sandTableChat);
        EQCheckUpReport eqCheckUpReport = aiService.SandTableReport(sandTableChat);
        return Result.success(eqCheckUpReport);
    }

    /**
     * 沙盘用户聊天
     */
    @PostMapping("/sandtable/chat/user")
    @Operation(summary = "沙盘用户聊天")
    public Result sandTableChatAI(@RequestBody SandTableUserMessage sandTableUserMessage){
        log.info("sandTableChatAI:{}", sandTableUserMessage);
        dialogueRecordService.insertUserMessage(sandTableUserMessage);
        return Result.success();
    }

    /**
     * 朋友圈嘴替
     */
    @PostMapping("/momentsproxy")
    @Operation(summary = "朋友圈嘴替")
    public Result<List<String>> momentsProxyPost(@RequestBody MomentsProxyDTO momentsProxyDTO) {
        String userMessage = momentsProxyDTO.getUserMessage();
        log.info("momentsProxy:{}", userMessage);
        List<String> answer = aiService.momentsProxyProject(userMessage);
        return Result.success(answer);
    }

    /**
     * 情商教练
     */
    @PostMapping("/eqcoach")
    @Operation(summary = "情商教练")
    public Result<String> EQCoach(@RequestBody EQCoachDTO eqCoachDTO) {
        log.info("EQCoach:{}", eqCoachDTO);
        String answer = aiService.EqCoachProject(eqCoachDTO);
        return Result.success(answer);
    }

    /**
     * 约会特工
     */
    @PostMapping(value = "/datemanus")
    @Operation(summary = "约会特工")
    public Result<String> DateManus(@RequestBody String userMessage) {
        log.info("DateManus:{}", userMessage);
        String answer = aiService.DateManusProject(userMessage);
        return Result.success(answer);
    }

    /**
     * 约会特工（流式）
     */
    @PostMapping(value = "/datemanus/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "约会特工（流式）")
    public Flux<String> DateManusStream(@RequestBody String userMessage) {
        log.info("DateManusStream:{}", userMessage);
        return aiService.DateManusProjectStream(userMessage);
    }
}

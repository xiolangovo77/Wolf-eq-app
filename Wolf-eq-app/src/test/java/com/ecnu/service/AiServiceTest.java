package com.ecnu.service;

import com.ecnu.model.entity.EQCheckUpReport;
import com.ecnu.model.entity.SweepMines;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest
@Slf4j
class AiServiceTest {
    @Resource
    private AiService aiService;

    @Test
    void sweepMinesProject() {
        SweepMines sweepMines = new SweepMines();
        sweepMines.setScenarioDescription("微信私聊");
        sweepMines.setOpponentIdentity("暗恋女生");
        sweepMines.setRelationship("刚加好友");
        sweepMines.setOpponentSay("我今天好难过");
        sweepMines.setSelfSay("嗯嗯");
        EQCheckUpReport report = aiService.SweepMinesProject(sweepMines);
        log.info("report:{}",report);
        Assertions.assertNotNull(report);
    }
}
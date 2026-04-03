package com.ecnu.manus;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@Slf4j
@SpringBootTest
class WolfManusTest {
    @Resource
    private DateManus dateManus;

    @Test
    void test(){
//        String result = dateManus.run("1加1等于几？");
        String result = dateManus.run("我明天晚上准备去泉州和女朋友约会，预算500，你帮我规划一下");
        log.info(result);
    }
}
package com.ecnu.utils;

import org.springframework.core.io.ClassPathResource;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Slf4j
public class PromptReaderUtil {

    /**
     * 从 resources/prompt 目录下读取指定文件名的内容
     * * @param fileName 文件名，例如 "my-prompt.txt"
     * @return 文件的文本内容
     */
    public static String readPromptFile(String fileName) {
        // 注意：路径前不需要加 "/"，默认就是从 resources (classpath) 根目录开始匹配
        String path = "prompt/" + fileName; 
        
        try {
            ClassPathResource resource = new ClassPathResource(path);
            // 使用 try-with-resources 确保流会被自动关闭，防止内存泄漏
            try (InputStream inputStream = resource.getInputStream()) {
                // readAllBytes() 是 Java 9 引入的极简写法，一行代码搞定流转字符串
                return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            log.error("读取 prompt 文件失败: {}", path, e);
            // 结合你之前的全局异常处理器，这里可以直接抛出你的自定义业务异常
            // throw new BusinessException("提示词文件读取失败");
            throw new RuntimeException("读取文件失败: " + fileName, e);
        }
    }
}
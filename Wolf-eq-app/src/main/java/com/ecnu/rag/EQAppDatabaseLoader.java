package com.ecnu.rag;

import com.ecnu.model.entity.Moment;
import com.ecnu.service.MomentService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@Slf4j
class EQAppDatabaseLoader {

    @Resource
    private MomentService momentService;
    public List<Document> loadFromDatabase() {
        List<Document> documentList = new ArrayList<>();
        try {
            List<Moment> moments = momentService.listAll();
            for (Moment moment : moments) {
                if (moment == null) {
                    continue;
                }
                if (moment.getId() == null) {
                    log.warn("跳过无主键 Moment 数据，无法生成固定向量ID");
                    continue;
                }
                String content = buildContent(moment);
                if (content.isBlank()) {
                    continue;
                }
                documentList.add(new Document(buildDocumentId(moment.getId()), content, buildMetadata(moment)));
            }
        } catch (Exception e) {
            log.error("数据库文档加载失败", e);
        }
        return documentList;
    }

    private String buildContent(Moment moment) {
        String content = moment.getContent() == null ? "" : moment.getContent().trim();
        String sceneDescription = moment.getSceneDescription() == null ? "" : moment.getSceneDescription().trim();
        if (content.isBlank()) {
            return "场景描述: " + sceneDescription;
        }
        if (sceneDescription.isBlank()) {
            return "文案: " + content;
        }
        return "文案: " + content + "\n场景描述: " + sceneDescription;
    }

    private Map<String, Object> buildMetadata(Moment moment) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("source", "moment_table");
        metadata.put("momentId", moment.getId());
        metadata.put("syncStatus", moment.getSyncStatus());
        metadata.put("isDeleted", moment.getIsDeleted());
        metadata.put("createTime", moment.getCreateTime() == null ? null : moment.getCreateTime().toString());
        metadata.put("updateTime", moment.getUpdateTime() == null ? null : moment.getUpdateTime().toString());
        return metadata;
    }

    private String buildDocumentId(Long momentId) {
        return UUID.nameUUIDFromBytes(("moment-" + momentId).getBytes(StandardCharsets.UTF_8)).toString();
    }
}

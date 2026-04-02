package com.ecnu.utils;

import com.ecnu.model.entity.Moment;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;

import java.util.ArrayList;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
public final class MomentDocumentUtil {

    private MomentDocumentUtil() {
    }

    public static List<Document> convertToDocuments(List<Moment> moments) {
        List<Document> documentList = new ArrayList<>();
        if (moments == null || moments.isEmpty()) {
            return documentList;
        }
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
        return documentList;
    }

    private static String buildContent(Moment moment) {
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

    private static Map<String, Object> buildMetadata(Moment moment) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("source", "moment_table");
        metadata.put("momentId", moment.getId());
        metadata.put("syncStatus", moment.getSyncStatus());
        metadata.put("isDeleted", moment.getIsDeleted());
        metadata.put("createTime", moment.getCreateTime() == null ? null : moment.getCreateTime().toString());
        metadata.put("updateTime", moment.getUpdateTime() == null ? null : moment.getUpdateTime().toString());
        return metadata;
    }

    private static String buildDocumentId(Long momentId) {
        return UUID.nameUUIDFromBytes(("moment-" + momentId).getBytes(StandardCharsets.UTF_8)).toString();
    }
}

package com.ecnu.task;

import com.ecnu.constant.SyncStatusConstants;
import com.ecnu.model.entity.Moment;
import com.ecnu.service.MomentService;
import com.ecnu.utils.MomentDocumentUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class MomentSyncTask {

    private static final int EMBEDDING_BATCH_SIZE = 25;

    @Resource
    private MomentService momentService;

    @Resource
    private VectorStore vectorStore;

    @Scheduled(cron = "0 * * * * ?")
    public void syncMomentsToVectorStore() {
        List<Moment> notSyncedMoments = momentService.listBySyncStatus(SyncStatusConstants.NOT_SYNCED);
        if (notSyncedMoments == null || notSyncedMoments.isEmpty()) {
            return;
        }

        List<Document> documentList = MomentDocumentUtil.convertToDocuments(notSyncedMoments);
        if (documentList.isEmpty()) {
            return;
        }

        int totalSyncedCount = 0;
        for (int start = 0; start < documentList.size(); start += EMBEDDING_BATCH_SIZE) {
            int end = Math.min(start + EMBEDDING_BATCH_SIZE, documentList.size());
            List<Document> batch = documentList.subList(start, end);
            try {
                vectorStore.add(batch);
                List<Long> syncedMomentIds = extractSyncedMomentIds(batch);
                if (!syncedMomentIds.isEmpty()) {
                    momentService.updateSyncStatusByIds(syncedMomentIds, SyncStatusConstants.SYNCED);
                    totalSyncedCount += syncedMomentIds.size();
                }
            } catch (Exception e) {
                log.error("定时同步文案到向量库失败，批次区间[{}, {})", start, end, e);
            }
        }
        log.info("定时同步文案到向量库完成，待同步{}条，成功更新状态{}条", documentList.size(), totalSyncedCount);
    }

    private List<Long> extractSyncedMomentIds(List<Document> documentList) {
        List<Long> momentIds = new ArrayList<>();
        for (Document document : documentList) {
            if (document == null) {
                continue;
            }
            Map<String, Object> metadata = document.getMetadata();
            if (metadata == null) {
                continue;
            }
            Object momentId = metadata.get("momentId");
            if (momentId instanceof Number number) {
                momentIds.add(number.longValue());
                continue;
            }
            if (momentId instanceof String idText && !idText.isBlank()) {
                try {
                    momentIds.add(Long.parseLong(idText));
                } catch (NumberFormatException ignored) {
                    log.warn("文档metadata中的momentId无法解析为Long: {}", idText);
                }
            }
        }
        return momentIds;
    }
}

package com.ecnu.service.impl;

import com.ecnu.constant.DeletedStatusConstants;
import com.ecnu.constant.SyncStatusConstants;
import com.ecnu.mapper.MomentMapper;
import com.ecnu.model.entity.Moment;
import com.ecnu.service.MomentService;
import com.ecnu.utils.MomentDocumentUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class MomentServiceImpl implements MomentService {

    @Resource
    private MomentMapper momentMapper;

    @Resource
    private VectorStore vectorStore;

    @Override
    public List<Moment> listAll() {
        return momentMapper.listAll();
    }

    @Override
    public List<Moment> listBySyncStatus(Integer syncStatus) {
        return momentMapper.listBySyncStatus(syncStatus);
    }

    @Override
    public Moment getById(Long id) {
        return momentMapper.getById(id);
    }

    @Override
    public void insert(Moment moment) {
        moment.setIsDeleted(SyncStatusConstants.NOT_SYNCED);
        moment.setSyncStatus(DeletedStatusConstants.NOT_DELETED);
        momentMapper.insert(moment);
    }

    @Override
    public void update(Moment moment) {
        deleteVectorByMomentId(moment == null ? null : moment.getId());
        if (moment != null) {
            moment.setSyncStatus(SyncStatusConstants.NOT_SYNCED);
        }
        momentMapper.update(moment);
    }

    @Override
    public void updateSyncStatusByIds(List<Long> ids, Integer syncStatus) {
        if (ids == null || ids.isEmpty() || syncStatus == null) {
            return;
        }
        momentMapper.updateSyncStatusByIds(ids, syncStatus);
    }

    @Override
    public void deleteById(Long id) {
        deleteVectorByMomentId(id);
        momentMapper.deleteById(id);
    }

    private void deleteVectorByMomentId(Long momentId) {
        if (momentId == null) {
            return;
        }
        try {
            vectorStore.delete(List.of(MomentDocumentUtil.buildDocumentId(momentId)));
            log.info("删除 moment={} 对应向量成功", momentId);
        } catch (Exception e) {
            log.error("删除 moment={} 对应向量失败", momentId, e);
        }
    }
}

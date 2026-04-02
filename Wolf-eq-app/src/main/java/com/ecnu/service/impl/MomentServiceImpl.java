package com.ecnu.service.impl;

import com.ecnu.constant.DeletedStatusConstants;
import com.ecnu.constant.SyncStatusConstants;
import com.ecnu.mapper.MomentMapper;
import com.ecnu.model.entity.Moment;
import com.ecnu.service.MomentService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MomentServiceImpl implements MomentService {

    @Resource
    private MomentMapper momentMapper;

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
        momentMapper.deleteById(id);
    }
}

package com.ecnu.service;

import com.ecnu.model.entity.Moment;

import java.util.List;

public interface MomentService {

    List<Moment> listAll();

    List<Moment> listBySyncStatus(Integer syncStatus);

    Moment getById(Long id);

    void insert(Moment moment);

    void update(Moment moment);

    void updateSyncStatusByIds(List<Long> ids, Integer syncStatus);

    void deleteById(Long id);
}

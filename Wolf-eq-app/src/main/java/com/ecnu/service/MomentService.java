package com.ecnu.service;

import com.ecnu.model.entity.Moment;

import java.util.List;

public interface MomentService {

    List<Moment> listAll();

    Moment getById(Long id);

    void insert(Moment moment);

    void update(Moment moment);

    void deleteById(Long id);
}

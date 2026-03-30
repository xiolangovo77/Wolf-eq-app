package com.ecnu.service;


import com.ecnu.model.dto.UserLoginDTO;
import com.ecnu.model.entity.User;

public interface UserService {
    User wxLogin(UserLoginDTO userLoginDTO);
}

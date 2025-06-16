package com.dzikriananda.multimatic_backend.interfaces;

import com.dzikriananda.multimatic_backend.dto.RegisterDto;
import com.dzikriananda.multimatic_backend.model.User;

import java.util.List;
import java.util.Set;

public interface AuthService {
    void saveUser(RegisterDto userData);
    User findUserByEmail(String email);
    List<User> findAllUser();
    Void saveUserLoggedCache(String email);
    Boolean matchPassword(String plainPassword,String hashedPassword);
    Set<Object> getAllLoggedUsers();
}
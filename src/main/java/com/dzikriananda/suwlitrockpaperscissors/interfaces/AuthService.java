package com.dzikriananda.suwlitrockpaperscissors.interfaces;

import com.dzikriananda.suwlitrockpaperscissors.dto.RegisterDto;
import com.dzikriananda.suwlitrockpaperscissors.model.database_model.User;

import java.util.List;
import java.util.Set;

public interface AuthService {
    void saveUser(RegisterDto userData);
    User findUserByEmail(String email);
    List<User> findAllUser();
    Void saveUserLoggedCache(String email);
    Boolean matchPassword(String plainPassword,String hashedPassword);
    Set<Object> getAllLoggedUsers();

    String getUsername(String userId);

    String getUserIdByEmail(String email);

    User loginByGoogle(String googleIdToken);

    String getUserIdByEmailFromJwt(String jwtToken);
}
package com.dzikriananda.suwlitrockpaperscissors.service;

import com.dzikriananda.suwlitrockpaperscissors.dto.RegisterDto;
import com.dzikriananda.suwlitrockpaperscissors.interfaces.AuthService;
import com.dzikriananda.suwlitrockpaperscissors.model.database_model.User;
import com.dzikriananda.suwlitrockpaperscissors.repository.AuthRepository;
import com.dzikriananda.suwlitrockpaperscissors.util.StringHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;


@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private AuthRepository authRepository;

    @Autowired
    RedisService redisService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RedisTemplate<String, String> template;

    @Autowired
    private StringHelper stringHelper;

    @Autowired
    JwtService jwtService;


    @Override
    public void saveUser(RegisterDto registerDto) {
        String userId = stringHelper.generateUserId();
        List<Object[]> idResult = authRepository.findUserId(userId);
        while(idResult != null && !idResult.isEmpty()) {
            userId = stringHelper.generateUserId();
            idResult = authRepository.findUserId(userId);
            if(idResult == null || idResult.isEmpty()) {
                break;
            }
        }

        User userData = User
                .builder()
                .email(registerDto.getEmail())
                .username(registerDto.getUsername())
                .password(passwordEncoder.encode(registerDto.getPassword()))
                .userId(userId)
                .build();
        authRepository.saveUser(userData.getEmail(), userData.getUsername(), userData.getPassword(), userData.getUserId());
    }


    @Override
    public User findUserByEmail(String email) {
        List<User> users = authRepository.findUserByEmail(email);
        return users.isEmpty() ? null : users.get(0);
    }


    @Override
    public List<User> findAllUser() {
        return authRepository.findAllUser();
    }

    @Override
    public Boolean matchPassword(String plainPassword,String hashedPassword) {
        return passwordEncoder.matches(plainPassword,hashedPassword);
    }

    @Override
    public Void saveUserLoggedCache(String email) {
        redisService.saveSetData("loggedUsers",email);
        return null;
    }

    @Override
    public Set<Object> getAllLoggedUsers() {
        return redisService.getSetData("loggedUsers");
    }

    @Override
    public String getUsername(String userId) {
        List<Object> result = authRepository.findUsername(userId);
        String username = (String) result.get(0);
        return username;
    }

    @Override
    public String getUserIdByEmail(String email) {
        List<Object> result = authRepository.findUserIdByEmail(email);
        String userId = (String) result.get(0);
        return userId;
    }

    @Override
    public String getUserIdByEmailFromJwt(String jwtToken) {
        String email = jwtService.extractUsername(jwtToken);
        System.out.println("extracted email is : " + email);
        List<Object> result = authRepository.findUserIdByEmail(email);
        System.out.println("db res : " + result);
        String userId = (String) result.get(0);
        return userId;
    }


}

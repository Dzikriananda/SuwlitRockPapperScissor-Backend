package com.dzikriananda.suwlitrockpaperscissors.service;

import com.dzikriananda.suwlitrockpaperscissors.dto.RegisterDto;
import com.dzikriananda.suwlitrockpaperscissors.interfaces.AuthService;
import com.dzikriananda.suwlitrockpaperscissors.model.database_model.User;
import com.dzikriananda.suwlitrockpaperscissors.repository.AuthRepository;
import com.dzikriananda.suwlitrockpaperscissors.util.StringHelper;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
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

    @Autowired
    GoogleIdTokenVerifier googleIdTokenVerifier;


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
                .userId(userId)
                .build();
        if(registerDto.getPassword() != null){
            userData.setPassword(passwordEncoder.encode(registerDto.getPassword()));
        }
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
    public User loginByGoogle(String googleIdToken){
        try {
            GoogleIdToken idToken = googleIdTokenVerifier.verify(googleIdToken);
            if (idToken == null) {
                throw new IllegalAccessException("Invalid id_token");
            }
            String email = idToken.getPayload().getEmail();
            String username = email.split("@")[0];

            User userFromDb = findUserByEmail(email);
            //New User
            if (userFromDb == null) {
                System.out.println("New User, Registering..........");
                RegisterDto newUser = new RegisterDto(username,email,null);
                saveUser(newUser);
                userFromDb = findUserByEmail(email);
            } else {
                System.out.println("User Found, Logging In..........");
            }
            return userFromDb;

        } catch(Exception e){
            System.out.println("Error " + e.getMessage());
            return null;
        }
    }

    @Override
    public Set<Object> getAllLoggedUsers() {
        return redisService.getSetData("loggedUsers");
    }

    @Override
    public String getUsername(String userId) {
        if(userId == "Bot") {
            return "Bot";
        } else {
            List<Object> result = authRepository.findUsername(userId);
            String username = (String) result.get(0);
            return username;
        }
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

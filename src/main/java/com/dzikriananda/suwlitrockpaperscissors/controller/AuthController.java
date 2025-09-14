package com.dzikriananda.suwlitrockpaperscissors.controller;


import com.dzikriananda.suwlitrockpaperscissors.dto.GoogleSignInDto;
import com.dzikriananda.suwlitrockpaperscissors.dto.LoginDto;
import com.dzikriananda.suwlitrockpaperscissors.dto.RegisterDto;
import com.dzikriananda.suwlitrockpaperscissors.enums.Status;
import com.dzikriananda.suwlitrockpaperscissors.interfaces.AuthService;
import com.dzikriananda.suwlitrockpaperscissors.model.LoginResponse;
import com.dzikriananda.suwlitrockpaperscissors.model.ResponseClass;
import com.dzikriananda.suwlitrockpaperscissors.model.database_model.User;
import com.dzikriananda.suwlitrockpaperscissors.service.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Slf4j
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    JwtService jwtService;



    private static final Logger fileLogger = LoggerFactory.getLogger("Important");

    @GetMapping(value = "/hello-world")
    public ResponseEntity<String> helloWorld() {
        return ResponseEntity.ok().body("Hello World");
    }


    @PostMapping(value = "/register", consumes = "application/json", produces = "application/json")
    public ResponseEntity<ResponseClass> register(@RequestBody @Validated RegisterDto userData) {
        try {
            fileLogger.info(" ======== START REGISTRATION STATEMENT ========== ");
            authService.saveUser(userData);
            ResponseClass<?> response = new ResponseClass<>(null,Status.Success.name(),"User registered successfully");
            fileLogger.info(new ObjectMapper().writeValueAsString(userData));
            fileLogger.info(" ======== END REGISTRATION STATEMENT ========== ");
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (DataIntegrityViolationException e) {
            fileLogger.info("Error while register:" + e.getMessage());
            throw e;
        } catch (Exception e) {
            ResponseClass<?> response = new ResponseClass<>(null,Status.Error.name(),"Error: " + e.getMessage());
            fileLogger.info("Error while register:" + e.getMessage());
            fileLogger.info("Error type:" + e.getClass());
            return ResponseEntity.badRequest().body(response);
        }

    }


    @PostMapping(value = "/login", consumes = "application/json", produces = "application/json")
    public ResponseEntity login(@RequestBody @Validated LoginDto userData) {
        try {
            HttpHeaders headers = new HttpHeaders();
            fileLogger.info("Endpoint /login accesed with payload : " + userData.toString());
            if (userData.getUsername() == null && userData.getEmail() == null) {
                return new ResponseEntity<>(new ResponseClass<>(null,Status.Error.name(),"Username or Email must be not empty"), headers, HttpStatus.BAD_REQUEST);
            }

            User userFromDb = authService.findUserByEmail(userData.getEmail());

            if (userFromDb == null) {
                return new ResponseEntity<>(new ResponseClass<>(null,Status.Error.name(),"User with given email not found"), headers, HttpStatus.NOT_FOUND);
            }

            if (!authService.matchPassword(userData.getPassword(), userFromDb.getPassword())) {
                return new ResponseEntity<>(new ResponseClass<>(null,Status.Error.name(),"Credential is Wrong"), headers, HttpStatus.NOT_FOUND);
            }
            String jwtToken = jwtService.generateToken(userFromDb);
            LoginResponse response = new LoginResponse(userFromDb.getUserId(),userFromDb.getUsername(),userFromDb.getEmail(),jwtToken);
            ResponseClass loginResponse = new ResponseClass<LoginResponse>(response,Status.Success.name(),"Successfully logged in");
            authService.saveUserLoggedCache(userFromDb.getEmail());
            return ResponseEntity.status(HttpStatus.OK).body(loginResponse);
        } catch(Exception e) {
            log.info("Error at /login: " + e.getMessage());
            fileLogger.info("Error at /login: " + e.getMessage());
            return ResponseEntity.badRequest().body("An Error has Occured, Please Try Again Later");
        }
    }

    @PostMapping(value = "/google-login", consumes = "application/json", produces = "application/json")
    public ResponseEntity googleLogin(@RequestBody @Validated GoogleSignInDto userData) {
        try {
            System.out.println("Request come : " + userData.getGoogleIdToken() );
            User user = authService.loginByGoogle(userData.getGoogleIdToken());
            if(user != null) {
                System.out.println("User Found With : "+ user.getEmail() + "\n" + user.getUsername());
                String token = jwtService.generateToken(user);
                LoginResponse response = new LoginResponse(user.getUserId(),user.getUsername(),user.getEmail(),token);
                ResponseClass loginResponse = new ResponseClass<LoginResponse>(response,Status.Success.name(),"Successfully logged in With Google");
                return ResponseEntity.ok(loginResponse);
            } else {
                ResponseClass failedResponse = new ResponseClass(null,"Failed","Credential Invalid");
                return ResponseEntity.badRequest().body(failedResponse);
            }
        } catch (Exception e){
            ResponseClass failedResponse = new ResponseClass(null,"Failed","An Error Has Been Occured");
            return ResponseEntity.badRequest().body(failedResponse);
        }
    }

    @GetMapping("/logout")
    public ResponseEntity<Map<String,Object>> logout(HttpServletRequest request, HttpServletResponse response) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        new SecurityContextLogoutHandler().logout(request, response, authentication);
        Map<String, Object> map = new HashMap<>();
        map.put("name",authentication.getName());
        map.put("principal",authentication.getPrincipal());
        map.put("auth",authentication.getDetails());
        Authentication afterAuth = SecurityContextHolder.getContext().getAuthentication();
        map.put("isAuthenticated", afterAuth.isAuthenticated());
        return ResponseEntity.ok().body(map);
    }

    @GetMapping("/get-all-logged-users")
    public ResponseEntity<ResponseClass<Set<Object>>> getAllLoggedUsers() {
        Set<Object> loggedUsers = authService.getAllLoggedUsers();
        ResponseClass<Set<Object>> responseBody = new ResponseClass<Set<Object>>(loggedUsers,"success",null);
        return ResponseEntity.ok().body(responseBody);
    }




}

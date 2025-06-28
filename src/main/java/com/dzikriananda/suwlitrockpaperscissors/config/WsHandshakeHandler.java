package com.dzikriananda.suwlitrockpaperscissors.config;

import com.dzikriananda.suwlitrockpaperscissors.interfaces.AuthService;
import com.dzikriananda.suwlitrockpaperscissors.model.User;
import com.dzikriananda.suwlitrockpaperscissors.service.JwtService;
import com.dzikriananda.suwlitrockpaperscissors.util.customexception.JwtWsHandshakeException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeFailureException;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
public class WsHandshakeHandler extends DefaultHandshakeHandler {

    private final JwtService jwtService;
    private final AuthService authService;

    public WsHandshakeHandler(JwtService jwtService, AuthService authService) {
        this.jwtService = jwtService;
        this.authService = authService;
    }
    @Override
    protected Principal determineUser(ServerHttpRequest request,
                                      WebSocketHandler wsHandler,
                                      Map<String, Object> attributes) {
        String query = request.getURI().getQuery();
        Map<String, String> params = parseQueryParams(query);

        String userId = params.get("userId");
        String token = params.get("token");
        System.out.println(params);
        validateJwt(token);
        return () -> userId;
    }

    public void validateJwt(String token) {
        try {
            String userEmail = jwtService.extractUsername(token);
            User user = authService.findUserByEmail(userEmail);
            jwtService.isTokenValid(token,user);
        } catch(Exception e) {
            throw new JwtWsHandshakeException("Invalid JWT");
        }
    }

    private Map<String, String> parseQueryParams(String query) {
        Map<String, String> paramMap = new HashMap<>();
        if (query == null) return paramMap;

        String[] pairs = query.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=", 2); // only split at the first =
            if (keyValue.length == 2) {
                paramMap.put(keyValue[0], keyValue[1]);
            }
        }
        return paramMap;
    }

}


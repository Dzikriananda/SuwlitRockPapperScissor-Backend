package com.dzikriananda.suwlitrockpaperscissors.config;

import com.dzikriananda.suwlitrockpaperscissors.interfaces.AuthService;
import com.dzikriananda.suwlitrockpaperscissors.model.database_model.User;
import com.dzikriananda.suwlitrockpaperscissors.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.servlet.HandlerExecutionChain;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.io.IOException;
import java.util.ArrayList;


@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String[] KEYWORD_WHITELIST = {
            "actuator",
            "swagger-ui",
            "ws-game"
    };
    //websocket harus diwhitelist karena filter ini hanya bisa mendeteksi rest-api saja, bukan websocket


    private static final Logger fileLogger = LoggerFactory.getLogger("Important");

    @Autowired
    JwtService jwtService;

    @Autowired
    @Qualifier("requestMappingHandlerMapping") // Force Spring to use this specific bean
    private RequestMappingHandlerMapping handlerMapping;


    @Autowired
    AuthService authService;

    @Autowired
    private HandlerExceptionResolver handlerExceptionResolver;
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        System.out.println("Accessing JWT Authentication Filter");

        String authHeader = request.getHeader("Authorization");
        fileLogger.info("Request come from user : " + request.getRemoteAddr());
        log.info(authHeader);
        System.out.println("Request come from user : " + request.getRemoteAddr());


        String requestUri = request.getRequestURI();
        System.out.println("uri : "+ requestUri);
        System.out.println("Headers auth  " + authHeader);



        // Check if the endpoint exists exclude actuator or swagger endpoint
        // because it still can return 404 for actuator or swagger endpoint
        Boolean isEndpointWhitelisted = false;
        for(int i = 0; i < KEYWORD_WHITELIST.length;i++) {
            if(requestUri.contains(KEYWORD_WHITELIST[i])) {
                isEndpointWhitelisted = true;
                break;
            }
        }
        if(!isEndpointWhitelisted) {
            if (!doesEndpointExist(request)) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);  // Send 404 response if the URL doesn't exist
                response.getWriter().write("Endpoint not found: " + requestUri);
                return;
            }
        }


        //Check if the Bearer token exist in the request header
        if (authHeader == null || !authHeader.startsWith("Bearer ") || authHeader.contains("Unknown")) {
            System.out.println("Headers auth Not found ");
            filterChain.doFilter(request, response);
            log.info("Bearer not found");
            return;
        }
        try {
            final String jwt = authHeader.substring(7);
            System.out.println("Jwt : " +jwt);
            String userEmail = jwtService.extractUsername(jwt);
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            log.info(userEmail + "Has Accessed Endpoint" + request.getRequestURI());

            if (userEmail != null && authentication == null) {
                User user = authService.findUserByEmail(userEmail);
                if (jwtService.isTokenValid(jwt, user)) {
                    log.info(userEmail + "Has Valid Access" + request.getRequestURI());
                    UsernamePasswordAuthenticationToken authenticationCredential =
                            new UsernamePasswordAuthenticationToken(userEmail,null, new ArrayList<>());
                    authenticationCredential.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authenticationCredential);
                    filterChain.doFilter(request, response);
                }
            } else {
                log.info(authentication.getName());
            }
        } catch(Exception e) {
            log.info("error" + e.getMessage());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            handlerExceptionResolver.resolveException(request, response, null, e);
        }
    }

    // Check if the endpoint exists in the application's handler mappings
    private boolean doesEndpointExist(HttpServletRequest request) {
        try {
            // Get the request mapping handler from the application context
            HandlerExecutionChain handler = handlerMapping.getHandler(request);

            // Check if a handler exists for the given request
            HandlerMethod handlerMethod = (HandlerMethod) handlerMapping.getHandler(request).getHandler();

            return handlerMethod != null;  // Return true if handler exists
        } catch (Exception e) {
            log.error("Error checking if endpoint exists: " + e.getMessage());
        }
        return false;  // Endpoint not found
    }
}

package com.dzikriananda.multimatic_backend.controller;

import com.dzikriananda.multimatic_backend.model.WebSocketResponse;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.web.util.HtmlUtils;

@Controller
public class WebSocketController {


    @MessageMapping("/hello")
    @SendTo("/topic/greetings")
    public WebSocketResponse greeting(String message) throws Exception {
        Thread.sleep(1000); // simulated delay
        return new WebSocketResponse("Hello, " + HtmlUtils.htmlEscape(message) + "!");
    }

}
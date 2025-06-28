package com.dzikriananda.suwlitrockpaperscissors.model;


public class WebSocketResponse {

    private String name;

    public WebSocketResponse() {
    }

    public WebSocketResponse(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}

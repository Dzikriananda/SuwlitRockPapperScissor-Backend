package com.dzikriananda.suwlitrockpaperscissors.util;

import java.util.UUID;

public class StringHelper {

    public String generateUserId() {
        String randomStr = UUID.randomUUID().toString().replaceAll("[^a-zA-Z0-9]","").substring(0,16);
        return randomStr;

    }

    public String generateRoomId() {
        String randomStr = UUID.randomUUID().toString().replaceAll("[^a-zA-Z0-9]","").substring(0,6);
        return randomStr;

    }
}

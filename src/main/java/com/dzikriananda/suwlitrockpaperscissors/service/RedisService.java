package com.dzikriananda.suwlitrockpaperscissors.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class RedisService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    public void saveData(String key, Object value) {
        redisTemplate.opsForValue().set(key, value);
    }

    public void saveDataComplex(String hashMap, String key, Object value) {
        stringRedisTemplate.opsForHash().put(hashMap, key, value);
    }

    public void saveDataAsSet(String key, Object value) {
        redisTemplate.opsForSet().add(key,value);
    }

    public Set<Object> getSetData(String key) {
        return redisTemplate.opsForSet().members(key);
    }


    public Object getData(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    public void deleteData(String key) {
        redisTemplate.delete(key);
    }
}

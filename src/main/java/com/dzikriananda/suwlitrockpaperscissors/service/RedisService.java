package com.dzikriananda.suwlitrockpaperscissors.service;

import jakarta.annotation.Nullable;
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

    public void saveSimpleData(String key, Object value) {
        redisTemplate.opsForValue().set(key, value);
    }

    public void saveComplexData(String hashMap, String key, Object value) {
        stringRedisTemplate.opsForHash().put(hashMap, key, value);
    }

    public void saveSetData(String key, Object value) {
        redisTemplate.opsForSet().add(key,value);
    }


    /*
     Return a whole set, not a member of a set
    */
    public @Nullable Set<Object> getSetData(String key) {
        return redisTemplate.opsForSet().members(key);
    }

    public Boolean isDataExistInSet(String setName,String data) {
        return redisTemplate.opsForSet().isMember(setName,data);
    }

    /*
     Delete a member (single value) in a set
    */
    public Boolean deleteSetData(String setName,String data) {
        Long result = redisTemplate.opsForSet().remove(setName,data);
        if(result == 0) {
            return false;
        } else {
            return true;
        }
    }

    public Object getSimpleData(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    public void deleteData(String key) {
        redisTemplate.delete(key);
    }
}

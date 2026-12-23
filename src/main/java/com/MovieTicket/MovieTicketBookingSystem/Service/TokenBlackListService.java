package com.MovieTicket.MovieTicketBookingSystem.Service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@RequiredArgsConstructor
@Service

public class TokenBlackListService {

private final RedisTemplate<String,String> redisTemplate;

public void blacklistToken(String token,long remainingMillis){

    if(remainingMillis > 0){
        redisTemplate.opsForValue().set("blacklist"+ token ,"true",remainingMillis, TimeUnit.MILLISECONDS);
    }
}

public boolean isBlackListed(String token){
    return Boolean.TRUE.equals(redisTemplate.hasKey("blackList: " + token));
}



}

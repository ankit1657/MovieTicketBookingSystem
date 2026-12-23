package com.MovieTicket.MovieTicketBookingSystem.Service;


import lombok.RequiredArgsConstructor;

import org.reactivestreams.Publisher;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@RequiredArgsConstructor
@Service
public class SeatLockService {

    private final RedisTemplate<String,String> redisTemplate;
    private static final Duration LOCK_TTL = Duration.ofMinutes(10);


    private String getKey(Long showId, String seatNumber){
        return "seat_lock"+showId+":" + seatNumber;
    }
    // Seat 10 min ke liye lock karega
    public boolean lockSeat(Long showId, String seatNumber, String username){
          String key = getKey(showId,seatNumber);
          Boolean locked = redisTemplate.opsForValue().setIfAbsent(key,username,LOCK_TTL);
          return Boolean.TRUE.equals(locked);
    }

    // Check karega ki kya seat isi user ne lock ki hai
          public boolean isLockedByUser(Long showId,String seatNumber,String username){
            String lockedBy = redisTemplate.opsForValue().get(getKey(showId,seatNumber));
              return username.equals(lockedBy);
          }

          public void unlockSeat(Long showId, String seatNumber){
          redisTemplate.delete(getKey(showId,seatNumber));
          }

    public boolean isSeatLocked(Long showId, String seatNumber) {

        String key = "seat_lock" + showId + ":" + seatNumber;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
}

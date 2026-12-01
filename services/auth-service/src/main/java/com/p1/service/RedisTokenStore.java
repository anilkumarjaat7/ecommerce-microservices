package com.p1.service;

import java.time.Duration;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RedisTokenStore {

    private static final String OTP_KEY_PREFIX = "auth:otp:";
    private static final String REFRESH_TOKEN_KEY_PREFIX = "auth:refresh:";

    private final StringRedisTemplate redisTemplate;

    public RedisTokenStore(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void storeOtpHash(String email, String otpHash, Duration ttl) {
        redisTemplate.opsForValue().set(otpKey(email), otpHash, ttl);
    }

    public String getOtpHash(String email) {
        return redisTemplate.opsForValue().get(otpKey(email));
    }

    public void deleteOtpHash(String email) {
        redisTemplate.delete(otpKey(email));
    }

    public void storeRefreshToken(String tokenHash, Long userId, Duration ttl) {
        redisTemplate.opsForValue().set(
                refreshTokenKey(tokenHash), userId.toString(), ttl);
    }

    public String consumeRefreshToken(String tokenHash) {
        return redisTemplate.opsForValue()
                .getAndDelete(refreshTokenKey(tokenHash));
    }

    public void deleteRefreshToken(String tokenHash) {
        redisTemplate.delete(refreshTokenKey(tokenHash));
    }

    private String otpKey(String email) {
        return OTP_KEY_PREFIX + email;
    }

    private String refreshTokenKey(String tokenHash) {
        return REFRESH_TOKEN_KEY_PREFIX + tokenHash;
    }
}

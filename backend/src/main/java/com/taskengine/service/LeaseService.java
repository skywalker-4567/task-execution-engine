package com.taskengine.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class LeaseService {

    private static final long LEASE_TTL_MS = 30000;
    private final StringRedisTemplate redisTemplate;

    public LeaseService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    private String leaseKey(UUID taskId) {
        return "task:" + taskId + ":lease";
    }

    public boolean acquireLease(UUID taskId, String workerId) {
        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent(leaseKey(taskId), workerId, Duration.ofMillis(LEASE_TTL_MS));
        return Boolean.TRUE.equals(acquired);
    }

    public void renewLease(UUID taskId) {
        redisTemplate.expire(leaseKey(taskId), Duration.ofMillis(LEASE_TTL_MS));
    }

    public void releaseLease(UUID taskId) {
        redisTemplate.delete(leaseKey(taskId));
    }

    public boolean isLeaseActive(UUID taskId) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(leaseKey(taskId)));
    }

    public boolean acquireLease(UUID taskId, String workerId) {
        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent("task:" + taskId + ":lease", workerId, 30, TimeUnit.SECONDS);
        boolean result = Boolean.TRUE.equals(acquired);
        if (result) {
            log.info("[LEASE] Acquired | taskId={} workerId={}", taskId, workerId);
        } else {
            log.debug("[LEASE] Failed to acquire | taskId={} workerId={}", taskId, workerId);
        }
        return result;
    }

    public void renewLease(UUID taskId) {
        redisTemplate.expire("task:" + taskId + ":lease", 30, TimeUnit.SECONDS);
        log.debug("[LEASE] Renewed | taskId={}", taskId);
    }

    public void releaseLease(UUID taskId) {
        redisTemplate.delete("task:" + taskId + ":lease");
        log.info("[LEASE] Released | taskId={}", taskId);
    }
}
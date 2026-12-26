package com.example.exam.support;

/**
 * 统一维护 Redis key 前缀，确保多模块约定一致。
 */
public class RedisKeyBuilder {

    public String aiPendingQueue() {
        return "exam:ai:pending_queue";
    }
}

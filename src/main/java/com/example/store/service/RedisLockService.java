package com.example.store.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class RedisLockService {

    private final StringRedisTemplate redis;

    public RedisLockService(StringRedisTemplate redis) {
        this.redis = redis;
    }

    private static final DefaultRedisScript<Long>
            ACQUIRE_SCRIPT = new DefaultRedisScript<>(
            """
            if redis.call('EXISTS', KEYS[1]) == 1 then
                return nil
            end
    
            local token = redis.call('INCR', KEYS[2])
    
            redis.call(
                'SET',
                KEYS[1],
                ARGV[1] .. ':' .. token,
                'PX',
                ARGV[2]
            )
    
            return token
            """,
            Long.class
    );

    private static final DefaultRedisScript<Long>
            RELEASE_SCRIPT = new DefaultRedisScript<>(
            """
            if redis.call('GET', KEYS[1]) == ARGV[1] then
                return redis.call('DEL', KEYS[1])
            end
    
            return 0
            """,
            Long.class
    );

    public Optional<LockHandle> acquire(
            Long accountId,
            long ttlMs) {

        String lockKey =
                "lock:account:" + accountId;

        String counterKey =
                "fence:account:" + accountId;

        String owner = UUID.randomUUID().toString();

        Long token = redis.execute(
                ACQUIRE_SCRIPT,
                List.of(lockKey, counterKey),
                owner,
                String.valueOf(ttlMs)
        );

        if (token == null) {
            return Optional.empty();
        }

        return Optional.of(
                new LockHandle(
                        lockKey,
                        owner + ":" + token,
                        token
                )
        );
    }

    public boolean release(LockHandle handle) {

        Long result = redis.execute(
                RELEASE_SCRIPT,
                List.of(handle.lockKey()),
                handle.lockValue()
        );

        return result != null && result == 1;
    }

    public record LockHandle(
            String lockKey,
            String lockValue,
            Long fencingToken
    ) {}
}

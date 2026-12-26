package com.example.exam.service;

import com.example.exam.domain.ExamAnswer;
import com.example.exam.mapper.ExamAnswerMapper;
import com.example.exam.support.RedisKeyBuilder;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AiJudgeQueueService {

    private final ExamAnswerMapper examAnswerMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final RedisKeyBuilder redisKeyBuilder;
    private final ObjectMapper objectMapper;

    public AiJudgeQueueService(ExamAnswerMapper examAnswerMapper,
                               RedisTemplate<String, Object> redisTemplate,
                               RedisKeyBuilder redisKeyBuilder,
                               ObjectMapper objectMapper) {
        this.examAnswerMapper = examAnswerMapper;
        this.redisTemplate = redisTemplate;
        this.redisKeyBuilder = redisKeyBuilder;
        this.objectMapper = objectMapper;
    }

    /**
     * 将待判题作答推入 Redis 队列，供判题任务消费。
     */
    public void enqueuePendingAnswers(int batchSize) {
        List<ExamAnswer> pendingAnswers = examAnswerMapper.selectPendingAiJudge(batchSize);
        if (pendingAnswers.isEmpty()) {
            return;
        }
        String queueKey = redisKeyBuilder.aiPendingQueue();
        pendingAnswers.forEach(answer ->
            redisTemplate.opsForList().rightPush(queueKey, answer)
        );
        // 判题任务只需从队列中弹出即可与 AI 模块解耦
    }

    /**
     * 直接将刚提交的作答入队，减少二次查询。
     */
    public void enqueueAnswers(List<ExamAnswer> answers) {
        if (answers == null || answers.isEmpty()) {
            return;
        }
        String queueKey = redisKeyBuilder.aiPendingQueue();
        answers.forEach(answer -> {
            try {
                String answerJson = objectMapper.writeValueAsString(answer);
                System.out.println("--- [AI_JUDGE_ENQUEUE] --- ");
                System.out.println("Enqueuing answer JSON for Attempt ID: " + answer.getAttemptId());
                System.out.println("JSON: " + answerJson);
                System.out.println("---------------------------");
                redisTemplate.opsForList().rightPush(queueKey, answerJson);
            } catch (JsonProcessingException e) {
                // In a real application, you'd use a proper logger like SLF4J
                System.err.println("Failed to serialize ExamAnswer to JSON for ID: " + answer.getId());
                e.printStackTrace();
            }
        });
    }
}

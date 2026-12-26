package com.example.exam.service;

import com.example.exam.domain.ExamAnswer;
import com.example.exam.mapper.ExamAnswerMapper;
import com.example.exam.support.RedisKeyBuilder;
import com.fasterxml.jackson.databind.JsonNode;
import com.example.exam.domain.QuestionBank;
import com.example.exam.dto.AiGradingRequest;
import com.example.exam.mapper.QuestionBankMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Component
public class AiJudgeConsumer {

    private static final Logger log = LoggerFactory.getLogger(AiJudgeConsumer.class);

    private final RedisKeyBuilder redisKeyBuilder;
    private final RedisTemplate<String, Object> redisTemplate;
    private final RestTemplate restTemplate;
    private final ExamAnswerMapper examAnswerMapper;
    private final ObjectMapper objectMapper;
    private final QuestionBankMapper questionBankMapper;
    private final ExamService examService;

    public AiJudgeConsumer(RedisKeyBuilder redisKeyBuilder,
                           RedisTemplate<String, Object> redisTemplate,
                           RestTemplate restTemplate,
                           ExamAnswerMapper examAnswerMapper,
                           ObjectMapper objectMapper,
                           QuestionBankMapper questionBankMapper,
                           ExamService examService) {
        this.redisKeyBuilder = redisKeyBuilder;
        this.redisTemplate = redisTemplate;
        this.restTemplate = restTemplate;
        this.examAnswerMapper = examAnswerMapper;
        this.objectMapper = objectMapper;
        this.questionBankMapper = questionBankMapper;
        this.examService = examService;
    }


    @Scheduled(fixedDelay = 5000)
    public void consumeQueue() {
        String queueKey = redisKeyBuilder.aiPendingQueue();
        String jsonValue = (String) redisTemplate.opsForList().leftPop(queueKey);
        if (jsonValue != null) {
            try {
                ExamAnswer answer = objectMapper.readValue(jsonValue, ExamAnswer.class);
                System.out.println("--- [AI_JUDGE_CONSUME] --- ");
                System.out.println("Processing Answer ID: " + answer.getId());


                // The AI service needs the full question details to judge the answer.
                QuestionBank question = questionBankMapper.findById(answer.getQuestionId());
                answer.setQuestion(question);

                // Build the flat structure required by the AI service
                JsonNode answerJsonNode = objectMapper.readTree(question.getAnswerJson());
                Object correctAnswer = answerJsonNode.has("correct_answer") ? objectMapper.treeToValue(answerJsonNode.get("correct_answer"), Object.class) : null;
                Object score = answerJsonNode.has("score") ? answerJsonNode.get("score").asDouble() : 0.0;

                String userAnswerJsonString = answer.getUserAnswerJson();
                Object userAnswer = objectMapper.readTree(userAnswerJsonString);
                answer.setUserAnswerJson(null); // Exclude the original string field

                AiGradingRequest.AiGradingQuestion gradingQuestion = new AiGradingRequest.AiGradingQuestion(
                        answer.getQuestionId(),
                        question.getQuestionType().name(),
                        question.getStem(),
                        score,
                        correctAnswer,
                        userAnswer
                );

                AiGradingRequest requestPayload = new AiGradingRequest(List.of(gradingQuestion));
                String payload = objectMapper.writeValueAsString(requestPayload);

                String url = "http://localhost:5001/grade";

                System.out.println("Calling AI Service URL: " + url);
                System.out.println("Request Payload: " + payload);

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                HttpEntity<String> request = new HttpEntity<>(payload, headers);

                String response = restTemplate.postForObject(url, request, String.class);

                System.out.println("AI Service Response: " + response);

                JsonNode root = objectMapper.readTree(Optional.ofNullable(response).orElse("{}"));
                answer.setAiResultJson(root.toString());
                answer.setAiScore(BigDecimal.valueOf(root.path("results").path(0).path("score").asDouble(0)));
                answer.setIsCorrect(root.path("results").path(0).path("is_correct").asBoolean(false));
                answer.setFinalScore(answer.getAiScore());
                answer.setJudgeReason(root.path("reason").asText("自动判题"));

                System.out.println("Updating DB with AI Result for Answer ID: " + answer.getId());
                System.out.println("  - AI Score: " + answer.getAiScore());
                System.out.println("  - Is Correct: " + answer.getIsCorrect());
                System.out.println("  - AI Result JSON: " + answer.getAiResultJson());

                examAnswerMapper.updateAiJudgeResult(answer);

                System.out.println("Successfully processed Answer ID: " + answer.getId());

                // After each answer is graded, recalculate the total score for the attempt
                examService.recalculateAndSaveAttemptScore(answer.getAttemptId());

                System.out.println("---------------------------");

            } catch (Exception ex) {
                log.error("AI 判题失败: JSON: {}", jsonValue, ex);
                System.err.println("--- [AI_JUDGE_ERROR] --- ");
                System.err.println("Failed to process Answer JSON: " + jsonValue);
                ex.printStackTrace(System.err);
                System.err.println("-------------------------");
            }
        }
    }

}

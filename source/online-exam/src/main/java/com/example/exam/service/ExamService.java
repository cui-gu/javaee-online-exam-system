package com.example.exam.service;

import com.example.exam.domain.ExamAnswer;
import com.example.exam.domain.ExamAttempt;
import com.example.exam.domain.ExamPaper;
import com.example.exam.domain.ExamInvigilateLog;
import com.example.exam.domain.ExamPaperQuestion;
import com.example.exam.domain.QuestionBank;
import com.example.exam.mapper.ExamAnswerMapper;
import com.example.exam.mapper.ExamAttemptMapper;
import com.example.exam.mapper.ExamInvigilateLogMapper;
import com.example.exam.mapper.ExamPaperMapper;
import com.example.exam.mapper.ExamPaperQuestionMapper;
import com.example.exam.mapper.QuestionBankMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ExamService {

    private final ExamAttemptMapper examAttemptMapper;
    private final ExamAnswerMapper examAnswerMapper;
    private final ExamPaperService examPaperService;
    private final ExamInvigilateLogMapper invigilateLogMapper;
    private final AiJudgeQueueService aiJudgeQueueService;
    private final QuestionBankMapper questionBankMapper;
    private final ExamPaperMapper examPaperMapper;
    private final ExamPaperQuestionMapper examPaperQuestionMapper;

    public ExamService(ExamAttemptMapper examAttemptMapper,
                       ExamAnswerMapper examAnswerMapper,
                       ExamPaperService examPaperService,
                       ExamInvigilateLogMapper invigilateLogMapper,
                       AiJudgeQueueService aiJudgeQueueService,
                       QuestionBankMapper questionBankMapper,
                       ExamPaperMapper examPaperMapper,
                       ExamPaperQuestionMapper examPaperQuestionMapper) {
        this.examAttemptMapper = examAttemptMapper;
        this.examAnswerMapper = examAnswerMapper;
        this.examPaperService = examPaperService;
        this.invigilateLogMapper = invigilateLogMapper;
        this.aiJudgeQueueService = aiJudgeQueueService;
        this.questionBankMapper = questionBankMapper;
        this.examPaperMapper = examPaperMapper;
        this.examPaperQuestionMapper = examPaperQuestionMapper;
    }

    /**
     * 获取所有试卷的列表。
     *
     * @return 试卷列表。
     */
    public List<ExamPaper> listExamPapers() {
        return examPaperService.listAll();
    }

    /**
     * 根据ID获取单个试卷的详细信息。
     *
     * @param paperId 试卷ID。
     * @return 试卷对象。
     */
    public ExamPaper getExamPaper(Long paperId) {
        return examPaperService.getPaper(paperId);
    }

    /**
     * 根据ID获取一次考试尝试的记录。
     *
     * @param attemptId 考试记录ID。
     * @return 考试记录对象。
     */
    public ExamAttempt getAttempt(Long attemptId) {
        return examAttemptMapper.findById(attemptId);
    }

    /**
     * 开始一次新的考试或恢复未完成的考试。
     *
     * @param paperId 试卷ID。
     * @param userId  学生ID。
     * @return 考试记录的ID。
     * @throws IllegalStateException 如果考试已提交则抛出异常。
     */
    @Transactional
    public Long startExam(Long paperId, Long userId) {
        ExamAttempt existingAttempt = examAttemptMapper.findByPaperAndUser(paperId, userId);
        if (existingAttempt != null) {
            if (existingAttempt.getStatus() == ExamAttempt.Status.FINISHED) {
                throw new IllegalStateException("考试已经提交，无法重复开始");
            }
            return existingAttempt.getId();
        }

        ExamAttempt attempt = new ExamAttempt();
        attempt.setPaperId(paperId);
        attempt.setUserId(userId);
        attempt.setStatus(ExamAttempt.Status.IN_PROGRESS);
        attempt.setStartTime(LocalDateTime.now());
        attempt.setTotalScore(BigDecimal.ZERO);
        attempt.setAiScore(BigDecimal.ZERO);
        attempt.setManualAdjust(BigDecimal.ZERO);
        examAttemptMapper.insertAttempt(attempt);
        return attempt.getId();
    }

    /**
     * 提交答案，更新考试状态，并将答案放入AI判题队列。
     *
     * @param attemptId   考试记录ID。
     * @param answers     学生提交的答案列表。
     * @param submittedBy 提交者（"STUDENT" 或 "SYSTEM"）。
     */
    @Transactional
    public void submitAnswers(Long attemptId, List<ExamAnswer> answers, String submittedBy) {
        // Re-fetch the attempt to get the latest status as a server-side check against double submission
        ExamAttempt attempt = examAttemptMapper.findById(attemptId);
        if (attempt == null) {
            throw new IllegalArgumentException("Attempt not found: " + attemptId);
        }

        if (attempt.getStatus() == ExamAttempt.Status.FINISHED) {
            // This exception will be caught by the controller's exception handler
            throw new IllegalStateException("试卷已提交，请勿重复操作。");
        }

        LocalDateTime now = LocalDateTime.now();
        if (answers != null) {
            answers.forEach(answer -> {
                answer.setAttemptId(attemptId);
                
                // DRAWING 题型特殊处理：不入AI队列，直接给0分，等待人工评分
                if (answer.getQuestionType() == ExamAnswer.QuestionType.DRAWING) {
                    answer.setJudgeSource(ExamAnswer.JudgeSource.MANUAL);
                    answer.setFinalScore(BigDecimal.ZERO);
                    answer.setAiScore(BigDecimal.ZERO);
                    answer.setIsCorrect(false);
                    answer.setJudgeReason("绘图题，等待教师人工评分");
                } else {
                    answer.setJudgeSource(ExamAnswer.JudgeSource.AI);
                }
                
                answer.setCreatedAt(now);
                answer.setUpdatedAt(now);
            });
        }

        if (answers != null && !answers.isEmpty()) {
            System.out.println("--- [DB_INSERT_TRACE] --- ");
            System.out.println("Preparing to insert " + answers.size() + " answers for attemptId: " + attemptId);

            try {
                int rowsAffected = examAnswerMapper.insertBatch(answers);
                System.out.println("examAnswerMapper.insertBatch executed. Rows affected: " + rowsAffected);
            } catch (Exception e) {
                System.err.println("CRITICAL: Exception during batch insert!");
                e.printStackTrace();
                // Re-throw to ensure transaction rollback
                throw new RuntimeException("Database batch insert failed", e);
            }
            System.out.println("-------------------------");
        } else {
            System.out.println("--- [DB_INSERT_TRACE] --- ");
            System.out.println("Warning: Answer list is empty or null. No insertion for attemptId: " + attemptId);
            System.out.println("-------------------------");
        }

        examAttemptMapper.markSubmitted(attemptId, ExamAttempt.Status.FINISHED, now);

        // After inserting, the answers list in memory might not have the IDs or all DB-defaults.
        // It's better to re-fetch them to ensure we have the complete data for the queue.
        List<ExamAnswer> savedAnswers = examAnswerMapper.selectByAttemptId(attemptId);
        
        // 只将非DRAWING题型的答案入队AI判题
        List<ExamAnswer> aiAnswers = savedAnswers.stream()
            .filter(ans -> ans.getQuestionType() != ExamAnswer.QuestionType.DRAWING)
            .collect(java.util.stream.Collectors.toList());
        
        if (!aiAnswers.isEmpty()) {
            aiJudgeQueueService.enqueueAnswers(aiAnswers);
            System.out.println("--- [AI_JUDGE_QUEUE] --- ");
            System.out.println("Enqueued " + aiAnswers.size() + " non-DRAWING answers for AI judging");
            System.out.println("Skipped " + (savedAnswers.size() - aiAnswers.size()) + " DRAWING answers");
            System.out.println("-------------------------");
        }
    }

    /**
     * 准备用于前端展示的试卷，特别是确保问题选项的JSON被正确解析。
     *
     * @param paperId 试卷ID。
     * @return 包含已解析选项问题的试卷对象。
     */
    public ExamPaper prepareExamForView(Long paperId) {
        ExamPaper paper = getExamPaper(paperId);
        if (paper == null) {
            throw new IllegalArgumentException("Paper not found: " + paperId);
        }

        paper.getQuestions().stream()
             .map(ExamPaperQuestion::getQuestion)
             .filter(q -> q != null && q.getOptionsJson() != null && !q.getOptionsJson().isEmpty())
             .forEach(QuestionBank::getOptions); // 触发JSON解析

        return paper;
    }

    /**
     * 列出所有可供选择添加到试卷中的题库题目。
     *
     * @param paper 当前正在编辑的试卷，用于标记哪些题目已被选中。
     * @return 题库题目列表。
     */
    public List<QuestionBank> listSelectableQuestions(ExamPaper paper) {
        Map<Long, BigDecimal> scoreMap = paper == null || paper.getQuestions() == null
                ? Map.of()
                : paper.getQuestions().stream()
                .collect(Collectors.toMap(ExamPaperQuestion::getQuestionId,
                        ExamPaperQuestion::getScore));
        return examPaperService.markSelectedQuestions(paper, scoreMap);
    }

    /**
     * 获取所有可能的试卷发布状态。
     *
     * @return 状态字符串列表。
     */
    public List<String> listPublishStatuses() {
        return List.of("DRAFT", "PUBLISHED", "CLOSED");
    }

    /**
     * 更新一次考试记录的人工调整分数和评语。
     *
     * @param attemptId    考试记录ID。
     * @param manualAdjust 人工调整的分数。
     * @param feedback     评语或反馈。
     */
    public void updateManualScore(Long attemptId, BigDecimal manualAdjust, String feedback) {
        ExamAttempt attempt = examAttemptMapper.findById(attemptId);
        if (attempt == null) {
            throw new IllegalArgumentException("Attempt not found: " + attemptId);
        }
        attempt.setManualAdjust(manualAdjust);
        attempt.setFeedback(feedback);
        examAttemptMapper.updateManualAdjust(attempt);
    }

    /**
     * 根据考试记录ID获取所有答案。
     *
     * @param attemptId 考试记录ID。
     * @return 答案列表。
     */
    public List<ExamAnswer> listAnswers(Long attemptId) {
        return examAnswerMapper.selectByAttemptId(attemptId);
    }

    /**
     * 保存（新建或更新）一份试卷及其包含的问题。
     *
     * @param paper    试卷基本信息。
     * @param scoreMap 包含问题ID和对应分数的Map。
     * @return 保存后的试卷对象。
     */
    public ExamPaper saveExamPaper(ExamPaper paper, Map<Long, BigDecimal> scoreMap) {
        List<QuestionBank> selectedQuestions = scoreMap.entrySet().stream().map(entry -> {
            QuestionBank qb = new QuestionBank();
            qb.setId(entry.getKey());
            qb.setScore(entry.getValue());
            return qb;
        }).collect(Collectors.toList());
        Long paperId = examPaperService.savePaper(paper, selectedQuestions);
        return examPaperService.getPaper(paperId);
    }

    /**
     * 获取指定学生的所有考试记录。
     *
     * @param userId 学生ID。
     * @return 考试记录列表。
     */
    public List<ExamAttempt> listAttemptsByUser(Long userId) {
        return examAttemptMapper.listByUserId(userId);
    }

    /**
     * 获取系统内所有的考试记录。
     *
     * @return 所有考试记录的列表。
     */
    public List<ExamAttempt> listAllAttempts() {
        return examAttemptMapper.findAll();
    }

    /**
     * 获取指定考试记录的所有防作弊日志。
     *
     * @param attemptId 考试记录ID。
     * @return 日志列表。
     */
    public List<ExamInvigilateLog> listInvigilateLogs(Long attemptId) {
        return invigilateLogMapper.findByAttemptId(attemptId);
    }

    public boolean hasUserAttemptedPaper(Long userId, Long paperId) {
        return examAttemptMapper.countByUserIdAndPaperId(userId, paperId) > 0;
    }

    /**
     * 根据指定条件自动生成一份试卷。
     *
     * @param title       试卷标题。
     * @param description 试卷描述。
     * @param category    题目分类。
     * @param difficulty  题目难度。
     * @param totalScore  期望总分。
     * @param startTime   考试开始时间。
     * @param endTime     考试结束时间。
     * @param creatorId   创建者ID。
     */
    @Transactional
    public void generatePaper(String title, String description, ExamPaper.PublishStatus publishStatus, String category, String difficulty, BigDecimal totalScore, LocalDateTime startTime, LocalDateTime endTime, Long creatorId) {
        if (startTime.isAfter(endTime)) {
            throw new IllegalArgumentException("开始时间不能晚于结束时间。");
        }
        int durationMinutes = (int) Duration.between(startTime, endTime).toMinutes();

        List<QuestionBank> candidateQuestions = questionBankMapper.findQuestionsByCategoryAndDifficulty(category, difficulty);
        List<QuestionBank> selectedQuestions = selectQuestionsForPaper(candidateQuestions, totalScore);

        if (selectedQuestions.isEmpty()) {
            throw new IllegalStateException("题库中符合条件的题目不足以生成试卷。");
        }

        BigDecimal actualTotalScore = selectedQuestions.stream().map(QuestionBank::getScore).reduce(BigDecimal.ZERO, BigDecimal::add);

        ExamPaper paper = new ExamPaper();
        paper.setTitle(title);
        paper.setDescription(description);
        paper.setTotalScore(actualTotalScore);
        paper.setDurationMinutes(durationMinutes);
        paper.setStartTime(startTime);
        paper.setEndTime(endTime);
        paper.setCreatorId(creatorId);
        paper.setPublishStatus(publishStatus);
        examPaperMapper.insert(paper);

        List<ExamPaperQuestion> paperQuestions = selectedQuestions.stream().map(q -> {
            ExamPaperQuestion pq = new ExamPaperQuestion();
            pq.setPaperId(paper.getId());
            pq.setQuestionId(q.getId());
            pq.setScore(q.getScore());
            return pq;
        }).collect(Collectors.toList());
        examPaperQuestionMapper.insertBatch(paperQuestions);
    }

    /**
     * 记录一次防作弊事件。
     *
     * @param attemptId   考试记录ID。
     * @param eventType   事件类型。
     * @param eventDetail 事件详情。
     */
    public void logInvigilateEvent(Long attemptId, String eventType, String eventDetail) {
        ExamInvigilateLog log = new ExamInvigilateLog();
        log.setAttemptId(attemptId);
        log.setEventType(eventType);
        log.setEventDetail(eventDetail);
        log.setOccurredAt(LocalDateTime.now());
        invigilateLogMapper.insert(log);
    }

    /**
     * 删除一份试卷及其所有关联数据（考试记录、答案、日志等）。
     *
     * @param paperId 要删除的试卷ID。
     */
    @Transactional
    public void deletePaper(Long paperId) {
        List<ExamAttempt> attempts = examAttemptMapper.findByPaperId(paperId);

        if (attempts != null && !attempts.isEmpty()) {
            List<Long> attemptIds = attempts.stream().map(ExamAttempt::getId).collect(Collectors.toList());
            invigilateLogMapper.deleteByAttemptIds(attemptIds);
            examAnswerMapper.deleteByAttemptIds(attemptIds);
            examAttemptMapper.deleteByPaperId(paperId);
        }

        examPaperQuestionMapper.deleteByPaperId(paperId);
        examPaperMapper.deleteById(paperId);
    }

    /**
     * 自动选题的核心逻辑，尝试从候选题目中选出最接近期望总分的题目组合。
     *
     * @param candidateQuestions 候选题目列表。
     * @param totalScore         期望的总分。
     * @return 选中的题目列表。
     */
    private List<QuestionBank> selectQuestionsForPaper(List<QuestionBank> candidateQuestions, BigDecimal totalScore) {
        List<QuestionBank> selectedQuestions = new ArrayList<>();
        BigDecimal currentScore = BigDecimal.ZERO;

        List<QuestionBank> availableQuestions = new ArrayList<>(candidateQuestions);
        availableQuestions.sort(Comparator.comparing(QuestionBank::getScore).reversed());

        // First pass: Greedily select questions that fit.
        for (QuestionBank question : availableQuestions) {
            if (currentScore.add(question.getScore()).compareTo(totalScore) <= 0) {
                selectedQuestions.add(question);
                currentScore = currentScore.add(question.getScore());
            }
        }

        // Second pass: Try to fill the gap with smaller score questions.
        availableQuestions.removeAll(selectedQuestions);
        availableQuestions.sort(Comparator.comparing(QuestionBank::getScore));

        for (QuestionBank question : availableQuestions) {
            if (currentScore.compareTo(totalScore) < 0 && currentScore.add(question.getScore()).compareTo(totalScore) <= 0) {
                selectedQuestions.add(question);
                currentScore = currentScore.add(question.getScore());
            }
        }

        return selectedQuestions;
    }

    /**
     * Gathers all necessary data for rendering the exam taking page.
     *
     * @param attemptId The ID of the current exam attempt.
     * @return An ExamPageDTO containing the attempt, paper, and remaining time.
     */
    public com.example.exam.dto.ExamPageDTO getExamPageData(Long attemptId) {
        ExamAttempt attempt = getAttempt(attemptId);
        if (attempt == null) {
            throw new IllegalArgumentException("Attempt not found: " + attemptId);
        }

        ExamPaper fullPaper = prepareExamForView(attempt.getPaperId());
        if (fullPaper == null) {
            throw new IllegalArgumentException("Paper not found: " + attempt.getPaperId());
        }

        System.out.println("--- [DEBUG] Loaded paper from DB ---");
        System.out.println("Paper ID: " + fullPaper.getId());
        System.out.println("Duration from DB: " + fullPaper.getDurationMinutes());
        System.out.println("-------------------------------------");

        LocalDateTime startTime = attempt.getStartTime();
        Integer durationMinutes = fullPaper.getDurationMinutes();
        
        // Debug output
        System.out.println("--- [EXAM_TIME_TRACE in Service] --- ");
        System.out.println("Database Attempt Start Time: " + startTime);
        System.out.println("Paper Duration Minutes: " + durationMinutes);
        
        // Handle null or zero duration
        if (durationMinutes == null || durationMinutes <= 0) {
            durationMinutes = 120; // Default to 2 hours
            System.out.println("Duration was null or zero, using default: " + durationMinutes + " minutes");
        }
        
        LocalDateTime deadline = startTime.plusMinutes(durationMinutes);
        System.out.println("Calculated Deadline: " + deadline);
        System.out.println("-------------------------------------");

        java.util.Date deadlineAsDate = java.util.Date.from(deadline.atZone(java.time.ZoneId.systemDefault()).toInstant());

        return new com.example.exam.dto.ExamPageDTO(attempt, fullPaper, deadlineAsDate);
    }

    @Transactional
    public void recalculateAndSaveAttemptScore(Long attemptId) {
        BigDecimal totalScore = examAnswerMapper.sumScoresByAttemptId(attemptId);
        if (totalScore == null) {
            totalScore = BigDecimal.ZERO;
        }

        ExamAttempt attempt = new ExamAttempt();
        attempt.setId(attemptId);
        attempt.setAiScore(totalScore);
        attempt.setTotalScore(totalScore); // Assuming total_score is initially driven by ai_score

        examAttemptMapper.updateScores(attempt);
        System.out.println("--- [SCORE_RECALCULATION] --- ");
        System.out.println("Recalculated scores for Attempt ID: " + attemptId + ". New Total Score: " + totalScore);
        System.out.println("-----------------------------");
    }
}

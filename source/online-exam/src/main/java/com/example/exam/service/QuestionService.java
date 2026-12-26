package com.example.exam.service;

import com.example.exam.domain.QuestionBank;
import com.example.exam.mapper.QuestionBankMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class QuestionService {

    private static final TypeReference<Map<String, String>> STRING_MAP = new TypeReference<>() {};

    private final QuestionBankMapper questionBankMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public QuestionService(QuestionBankMapper questionBankMapper) {
        this.questionBankMapper = questionBankMapper;
    }

    public List<QuestionBank> listQuestions(String keyword, String questionType) {
        List<QuestionBank> questions = questionBankMapper.search(keyword, questionType);
        questions.forEach(this::hydrateOptions);
        return questions;
    }

    public List<QuestionBank> findAll() {
        List<QuestionBank> questions = questionBankMapper.findAll();
        questions.forEach(this::hydrateOptions);
        return questions;
    }

    public QuestionBank getQuestion(Long id) {
        System.out.println("--- QuestionService.getQuestion ---");
        System.out.println("ID: " + id);
        
        if (id == null) {
            System.out.println("ID is null, returning null");
            return null;
        }
        
        try {
            System.out.println("Calling mapper.findById(" + id + ")");
            QuestionBank question = questionBankMapper.findById(id);
            
            if (question == null) {
                System.out.println("Question not found");
                return null;
            }
            
            System.out.println("Question found, hydrating options...");
            hydrateOptions(question);
            System.out.println("Question ready");
            return question;
            
        } catch (Exception e) {
            System.err.println("ERROR in getQuestion:");
            e.printStackTrace();
            throw e;
        }
    }

    public void saveQuestion(QuestionBank question) {
        System.out.println("--- QuestionService.saveQuestion ---");
        System.out.println("Question type: " + question.getQuestionType());
        
        if (question.getStatus() == null) {
            question.setStatus(1);
        }
        if (question.getCreatorId() == null) {
            question.setCreatorId(1L);
        }
        
        // Handle options_json based on question type
        QuestionBank.QuestionType type = question.getQuestionType();
        if (type == QuestionBank.QuestionType.FILL || 
            type == QuestionBank.QuestionType.SHORT || 
            type == QuestionBank.QuestionType.DRAWING) {
            // These types don't need options, set to null for JSON column
            System.out.println("Question type doesn't need options, setting options_json to null");
            question.setOptionsJson(null);
        } else if (question.getOptions() != null && !question.getOptions().isEmpty()) {
            // SINGLE and MULTI types need options
            try {
                String optionsJson = objectMapper.writeValueAsString(question.getOptions());
                System.out.println("Setting options_json: " + optionsJson);
                question.setOptionsJson(optionsJson);
            } catch (Exception e) {
                System.err.println("ERROR serializing options:");
                e.printStackTrace();
            }
        } else {
            // No options provided, set to null
            System.out.println("No options provided, setting options_json to null");
            question.setOptionsJson(null);
        }
        
        if (question.getAnswerJson() == null && question.getQuestionType() != null) {
            question.setAnswerJson("{}");
        }
        
        System.out.println("Saving question with options_json: " + question.getOptionsJson());
        
        if (question.getId() == null) {
            question.setCreatedAt(LocalDateTime.now());
            questionBankMapper.insert(question);
        } else {
            questionBankMapper.update(question);
        }
        
        System.out.println("Question saved successfully");
    }

    public void deleteQuestion(Long id) {
        questionBankMapper.deleteById(id);
    }

    public List<String> findAllCategories() {
        return questionBankMapper.findDistinctCategories();
    }

    public void hydrateOptions(QuestionBank question) {
        System.out.println("--- hydrateOptions ---");
        
        if (question == null) {
            System.out.println("Question is null");
            return;
        }
        
        if (question.getOptionsJson() == null || question.getOptionsJson().isBlank()) {
            System.out.println("Options JSON is empty, setting empty map");
            question.setOptions(Collections.emptyMap());
            return;
        }
        
        try {
            System.out.println("Parsing options JSON...");
            question.setOptions(objectMapper.readValue(question.getOptionsJson(), STRING_MAP));
            System.out.println("Options parsed successfully");
        } catch (Exception ex) {
            System.err.println("ERROR parsing options:");
            ex.printStackTrace();
            question.setOptions(Collections.emptyMap());
        }
    }
}

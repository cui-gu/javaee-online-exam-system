package com.example.exam.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletRequest;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理所有未被捕获的异常
     * @param request 请求
     * @param e 异常
     * @return 错误页面
     */
    @ExceptionHandler(Exception.class)
    public ModelAndView handleException(HttpServletRequest request, Exception e) {
        // 打印到控制台
        System.err.println("========================================");
        System.err.println("=== GLOBAL EXCEPTION HANDLER ===");
        System.err.println("Request URL: " + request.getRequestURL());
        System.err.println("Request Method: " + request.getMethod());
        System.err.println("Exception Type: " + e.getClass().getName());
        System.err.println("Exception Message: " + e.getMessage());
        System.err.println("Stack Trace:");
        e.printStackTrace();
        System.err.println("========================================");
        
        // 记录详细的错误日志，方便后台排查问题
        logger.error("Request URL: {}, Exception: {}", request.getRequestURL(), e.getMessage(), e);

        // 创建并返回ModelAndView，指向统一的错误页面
        ModelAndView mav = new ModelAndView();
        mav.addObject("exception", e);
        mav.addObject("url", request.getRequestURL());
        mav.setViewName("error"); // 对应 /WEB-INF/jsp/error.jsp
        return mav;
    }
}

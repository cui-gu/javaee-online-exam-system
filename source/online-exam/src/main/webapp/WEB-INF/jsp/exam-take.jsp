<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ include file="includes/header.jspf" %>

<script>
    const deadlineObject = '${examData.deadline}';
    const deadlineMillis = ${examData.deadline.time};

    console.log('--- [JSP_DEBUG] ---');
    console.log('examData.deadline object:', deadlineObject);
    console.log('examData.deadline.time (millis):', deadlineMillis);

    // Set global variables for exam.js
    window.contextPath = '${pageContext.request.contextPath}';
    window.attemptId = '${examData.attempt.id}';
    window.endTimeMillis = deadlineMillis;

    console.log('window.attemptId set to:', window.attemptId);
    console.log('window.endTimeMillis set to:', window.endTimeMillis);
    console.log('-------------------');
</script>

<div class="container">
    <div class="card" style="display: flex; justify-content: space-between; align-items: center;">
        <div>
            <h2 style="margin: 0;">${examData.paper.title}</h2>
            <p>截止时间：<fmt:formatDate value="${examData.deadline}" pattern="yyyy-MM-dd HH:mm:ss" /></p>
        </div>
        <div style="display: flex; align-items: center; gap: 16px;">
            <div id="timer" style="font-size: 18px; font-weight: bold; color: #e74c3c;">00:00:00</div>
            <button class="btn btn-primary" onclick="submitExam(false);">提交试卷</button>
        </div>
    </div>

    <table style="width: 100%; border-spacing: 24px; table-layout: fixed;">
        <tr>
            <!-- 左侧题目区域 -->
            <td style="vertical-align: top;">
                <div class="exam-content">
                    <form id="exam-form" method="post" action="${pageContext.request.contextPath}/exam/attempt/${examData.attempt.id}/submit">
                        <c:forEach items="${examData.paper.questions}" var="pq" varStatus="idx">
                            <%-- Sanity check to ensure the associated question exists to prevent page crashes --%>
                            <c:if test="${not empty pq.question}">
                                <div class="question-card card" data-question-id="${pq.question.id}" data-question-type="${pq.question.questionType.name()}" data-question-index="${idx.index}" style="display: none;">
                                    <h3>第 ${idx.index + 1} 题 · ${pq.question.questionType} · ${pq.score} 分</h3>
                                    <p>${pq.question.stem}</p>
                                    <div class="answer-area">
                                        <c:choose>
                                            <c:when test="${pq.question.questionType.name() == 'SINGLE'}">
                                                <c:forEach items="${pq.question.options}" var="option">
                                                    <label class="answer-option">
                                                        <input type="radio" name="answers_${pq.question.id}" value="${option.key}"/>
                                                        <span>${option.key}. ${option.value}</span>
                                                    </label>
                                                </c:forEach>
                                            </c:when>
                                            <c:when test="${pq.question.questionType.name() == 'MULTI'}">
                                                <c:forEach items="${pq.question.options}" var="option">
                                                    <label class="answer-option">
                                                        <input type="checkbox" name="answers_${pq.question.id}" value="${option.key}"/>
                                                        <span>${option.key}. ${option.value}</span>
                                                    </label>
                                                </c:forEach>
                                            </c:when>
                                            <c:when test="${pq.question.questionType.name() == 'DRAWING'}">
                                                <div class="drawing-upload-area">
                                                    <input type="file" 
                                                           id="drawing_${pq.question.id}" 
                                                           name="drawing_${pq.question.id}" 
                                                           accept="image/*" 
                                                           multiple 
                                                           class="drawing-file-input"
                                                           style="display: none;"/>
                                                    <button type="button" class="btn btn-outline upload-btn" onclick="document.getElementById('drawing_${pq.question.id}').click();">
                                                        📷 上传图片
                                                    </button>
                                                    <div class="image-preview-container" id="preview_${pq.question.id}"></div>
                                                    <input type="hidden" name="answers_${pq.question.id}" id="answer_${pq.question.id}" value=""/>
                                                </div>
                                            </c:when>
                                            <c:otherwise>
                                                <textarea name="answers_${pq.question.id}" rows="5" class="form-control prevent-paste"></textarea>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>
                            </c:if>
                        </c:forEach>

                        <div class="exam-controls card">
                            <button type="button" class="btn btn-outline" id="prev-btn">上一题</button>
                            <button type="button" class="btn btn-outline" id="next-btn">下一题</button>
                        </div>
                    </form>
                </div>
            </td>

            <!-- 右侧导航栏 -->
            <td style="width: 250px; vertical-align: top;">
                <div class="exam-nav card">
                    <h4>题目导航</h4>
                    <div class="question-nav-grid">
                        <c:forEach items="${examData.paper.questions}" var="pq" varStatus="idx">
                            <div class="question-nav-item" data-question-index="${idx.index}">${idx.index + 1}</div>
                        </c:forEach>
                    </div>
                </div>
            </td>
        </tr>
    </table>
</div>

<script>
    const examForm = document.getElementById('exam-form');

    // --- Anti-Cheating Logic ---
    let leaveCount = 0;
    const attemptId = '${examData.attempt.id}';

    function logCheatingEvent(eventType, detail) {
        fetch(`${pageContext.request.contextPath}/exam/attempt/${attemptId}/log-invigilate`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ eventType: eventType, eventDetail: detail })
        });
    }

    // --- Prevent Paste Logic ---
    const textareas = document.querySelectorAll('textarea.prevent-paste');
    textareas.forEach(textarea => {
        textarea.addEventListener('paste', (event) => {
            event.preventDefault();
            const questionId = textarea.closest('.question-card').dataset.questionId;
            logCheatingEvent('PASTE_DETECTED', `用户尝试在题目ID ${questionId} 处粘贴内容`);
            // Optional: Show a small, non-blocking notification to the user
            alert('此题型不允许粘贴答案。');
        });
    });

    document.addEventListener('visibilitychange', () => {
        if (document.visibilityState === 'hidden') {
            leaveCount++;
            const detail = `第 ${leaveCount} 次切换屏幕`;
            logCheatingEvent('SWITCH_SCREEN', detail);

            if (leaveCount === 1) {
                alert('警告：检测到您已离开考试页面，此行为已被记录。请勿切屏，否则将自动提交试卷！');
            } else if (leaveCount >= 2) {
                alert('您已多次切屏，构成考试违规，系统将强制提交您的试卷。');
                submitExam(true); // Force submit
            }
        }
    });




    // --- Question Navigation Logic ---
    const questionCards = document.querySelectorAll('.question-card');
    const navItems = document.querySelectorAll('.question-nav-item');
    const prevBtn = document.getElementById('prev-btn');
    const nextBtn = document.getElementById('next-btn');
    let currentQuestionIndex = 0;

    function showQuestion(index) {
        // Hide all cards
        questionCards.forEach(card => card.style.display = 'none');
        // Show the target card
        questionCards[index].style.display = 'block';

        // Update nav item active state
        navItems.forEach(item => item.classList.remove('active'));
        navItems[index].classList.add('active');

        // Update button states
        prevBtn.disabled = index === 0;
        nextBtn.disabled = index === questionCards.length - 1;

        currentQuestionIndex = index;
    }

    // Event listeners for nav items
    navItems.forEach(item => {
        item.addEventListener('click', () => {
            const index = parseInt(item.getAttribute('data-question-index'));
            showQuestion(index);
        });
    });

    // Event listeners for prev/next buttons
    prevBtn.addEventListener('click', () => {
        if (currentQuestionIndex > 0) {
            showQuestion(currentQuestionIndex - 1);
        }
    });

    nextBtn.addEventListener('click', () => {
        if (currentQuestionIndex < questionCards.length - 1) {
            showQuestion(currentQuestionIndex + 1);
        }
    });

    // Mark question as answered
    const answerInputs = document.querySelectorAll('.answer-area input, .answer-area textarea');
    answerInputs.forEach(input => {
        input.addEventListener('change', () => {
            const card = input.closest('.question-card');
            const index = parseInt(card.getAttribute('data-question-index'));
            navItems[index].classList.add('answered');
        });
    });

    // Initial state
    showQuestion(0);

    // --- Drawing Upload Logic ---
    const contextPath = '${pageContext.request.contextPath}';
    const drawingInputs = document.querySelectorAll('.drawing-file-input');
    
    drawingInputs.forEach(input => {
        input.addEventListener('change', async function(e) {
            const files = Array.from(e.target.files);
            if (files.length === 0) return;

            const questionId = this.id.replace('drawing_', '');
            const previewContainer = document.getElementById('preview_' + questionId);
            const hiddenInput = document.getElementById('answer_' + questionId);

            // 显示上传中提示
            const loadingDiv = document.createElement('div');
            loadingDiv.className = 'upload-loading';
            loadingDiv.textContent = '上传中...';
            previewContainer.appendChild(loadingDiv);

            try {
                const formData = new FormData();
                files.forEach(file => formData.append('files', file));

                console.log('Uploading to:', contextPath + '/upload/drawing');
                console.log('Files:', files);

                const response = await fetch(contextPath + '/upload/drawing', {
                    method: 'POST',
                    body: formData
                });

                console.log('Response status:', response.status);
                console.log('Response ok:', response.ok);

                if (!response.ok) {
                    throw new Error('Upload failed with status: ' + response.status);
                }

                const result = await response.json();
                console.log('Upload result:', result);
                
                // 移除加载提示
                loadingDiv.remove();

                if (result.success && result.urls) {
                    // 清空之前的预览
                    previewContainer.innerHTML = '';
                    
                    // 显示图片预览
                    result.urls.forEach(url => {
                        console.log('Creating preview for URL:', url);
                        const imgWrapper = document.createElement('div');
                        imgWrapper.className = 'image-preview-item';
                        
                        const img = document.createElement('img');
                        img.src = url;
                        img.alt = '上传的图片';
                        img.onerror = function() {
                            console.error('Failed to load image:', url);
                        };
                        img.onload = function() {
                            console.log('Image loaded successfully:', url);
                        };
                        
                        const removeBtn = document.createElement('button');
                        removeBtn.type = 'button';
                        removeBtn.className = 'remove-image-btn';
                        removeBtn.textContent = '×';
                        removeBtn.onclick = function() {
                            removeImage(this, questionId, url);
                        };
                        
                        imgWrapper.appendChild(img);
                        imgWrapper.appendChild(removeBtn);
                        previewContainer.appendChild(imgWrapper);
                    });

                    // 保存URL到隐藏字段
                    const currentUrls = hiddenInput.value ? JSON.parse(hiddenInput.value) : { imageUrls: [] };
                    currentUrls.imageUrls = currentUrls.imageUrls.concat(result.urls);
                    hiddenInput.value = JSON.stringify(currentUrls);

                    // 标记为已作答
                    const card = input.closest('.question-card');
                    const index = parseInt(card.getAttribute('data-question-index'));
                    navItems[index].classList.add('answered');
                } else {
                    alert('上传失败: ' + (result.error || '未知错误'));
                }
            } catch (error) {
                if (loadingDiv && loadingDiv.parentNode) {
                    loadingDiv.remove();
                }
                console.error('Upload error:', error);
                alert('上传失败: ' + error.message + '\n请检查浏览器控制台获取详细信息');
            }
        });
    });

    // 移除图片函数
    window.removeImage = function(btn, questionId, urlToRemove) {
        const previewContainer = document.getElementById('preview_' + questionId);
        const hiddenInput = document.getElementById('answer_' + questionId);
        
        // 移除预览元素
        btn.parentElement.remove();
        
        // 更新隐藏字段
        const currentData = JSON.parse(hiddenInput.value || '{"imageUrls":[]}');
        currentData.imageUrls = currentData.imageUrls.filter(url => url !== urlToRemove);
        hiddenInput.value = JSON.stringify(currentData);
        
        // 如果没有图片了，移除已作答标记
        if (currentData.imageUrls.length === 0) {
            const card = previewContainer.closest('.question-card');
            const index = parseInt(card.getAttribute('data-question-index'));
            navItems[index].classList.remove('answered');
        }
    };
</script>

<style>
    .drawing-upload-area {
        display: flex;
        flex-direction: column;
        gap: 12px;
    }
    
    .upload-btn {
        width: fit-content;
    }
    
    .image-preview-container {
        display: flex;
        flex-wrap: wrap;
        gap: 12px;
        margin-top: 8px;
    }
    
    .image-preview-item {
        position: relative;
        width: 150px;
        height: 150px;
        border: 2px solid var(--border);
        border-radius: 8px;
        overflow: hidden;
    }
    
    .image-preview-item img {
        width: 100%;
        height: 100%;
        object-fit: cover;
    }
    
    .remove-image-btn {
        position: absolute;
        top: 4px;
        right: 4px;
        width: 24px;
        height: 24px;
        background: rgba(231, 76, 60, 0.9);
        color: white;
        border: none;
        border-radius: 50%;
        cursor: pointer;
        font-size: 18px;
        line-height: 1;
        display: flex;
        align-items: center;
        justify-content: center;
    }
    
    .remove-image-btn:hover {
        background: rgba(192, 57, 43, 1);
    }
    
    .upload-loading {
        padding: 12px;
        background: var(--card-bg);
        border: 1px dashed var(--border);
        border-radius: 8px;
        text-align: center;
        color: var(--muted);
    }
</style>

<script src="${pageContext.request.contextPath}/resources/js/exam.js"></script>

<%@ include file="includes/footer.jspf" %>

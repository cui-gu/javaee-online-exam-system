document.addEventListener('DOMContentLoaded', () => {
    const attemptId = window.attemptId;
    const endTime = window.endTimeMillis;
    const questions = document.querySelectorAll('.question-card');
    const navButtons = document.querySelectorAll('.q-nav-btn');

    // Enhanced Debug output
    console.log('--- [EXAM.JS DEBUG] ---');
    console.log('Attempt ID from window:', attemptId);
    console.log('End Time (millis) from window:', endTime);
    console.log('Current Time (millis):', new Date().getTime());
    console.log('Is endTime a number?', typeof endTime === 'number');
    if (typeof endTime === 'number') {
        console.log('Time difference (ms):', endTime - new Date().getTime());
        console.log('End time as Date:', new Date(endTime));
    }
    console.log('-----------------------');

    // Smooth scroll to question when nav button is clicked
    navButtons.forEach(btn => {
        btn.addEventListener('click', () => {
            const index = btn.dataset.questionIndex;
            const questionCard = document.getElementById(`question-${index}`);
            if (questionCard) {
                questionCard.scrollIntoView({ behavior: 'smooth', block: 'start' });
            }
        });
    });

    // Mark question as answered
    document.getElementById('exam-form').addEventListener('change', (e) => {
        if (e.target.name.startsWith('answers_')) {
            const questionCard = e.target.closest('.question-card');
            if (questionCard) {
                const questionIndex = questionCard.id.replace('question-', '');
                const navButton = document.querySelector(`.question-nav-item[data-question-index='${questionIndex}']`);
                if (navButton) {
                    navButton.classList.add('answered');
                }
            }
        }
    });

    // Timer logic
    const timerEl = document.getElementById('timer');
    if (timerEl && endTime) {
        console.log('Timer started with end time:', new Date(endTime));
        
        const interval = setInterval(() => {
            const now = new Date().getTime();
            const distance = endTime - now;
            
            console.log('Timer check - Distance:', distance, 'ms');
            
            if (distance < 0) {
                clearInterval(interval);
                timerEl.textContent = "时间到！";
                console.log('TIME REACHED - Auto submitting exam...');
                
                // Call the existing submitExam function from JSP with force=true
                if (typeof submitExam === 'function') {
                    console.log('Calling submitExam(true)');
                    submitExam(true);
                } else {
                    console.error('submitExam function not found!');
                    // Fallback: try to submit manually
                    fallbackAutoSubmit();
                }
                return;
            }
            
            const h = Math.floor((distance % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60));
            const m = Math.floor((distance % (1000 * 60 * 60)) / (1000 * 60));
            const s = Math.floor((distance % (1000 * 60)) / 1000);
            timerEl.textContent = `${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`;
        }, 1000);
    } else {
        console.error('Timer element or end time not found!');
        console.log('Timer element exists:', !!timerEl);
        console.log('End time exists:', !!endTime);
    }

    function collectAnswers() {
        const answers = [];
        const questionCards = document.querySelectorAll('.question-card');

        questionCards.forEach(card => {
            const questionId = card.getAttribute('data-question-id');
            const questionType = card.getAttribute('data-question-type');
            let userAnswerJson = '';
            const selectorPrefix = `[name="answers_${questionId}"]`;

            switch (questionType) {
                case 'SINGLE':
                    const checkedRadio = card.querySelector(`${selectorPrefix}:checked`);
                    if (checkedRadio) {
                        userAnswerJson = JSON.stringify({ answer: checkedRadio.value });
                    }
                    break;

                case 'MULTI':
                    const checkedBoxes = Array.from(card.querySelectorAll(`${selectorPrefix}:checked`)).map(cb => cb.value).sort();
                    if (checkedBoxes.length > 0) {
                        userAnswerJson = JSON.stringify({ answers: checkedBoxes });
                    }
                    break;

                case 'DRAWING':
                    // 从隐藏字段获取图片URL
                    const hiddenInput = card.querySelector(`#answer_${questionId}`);
                    if (hiddenInput && hiddenInput.value) {
                        userAnswerJson = hiddenInput.value;
                    }
                    break;

                default: // For FILL, SHORT, etc.
                    const textarea = card.querySelector('textarea');
                    if (textarea && textarea.value.trim() !== '') {
                        userAnswerJson = JSON.stringify({ answer: textarea.value.trim() });
                    }
                    break;
            }

            answers.push({
                questionId: parseInt(questionId),
                questionType: questionType,
                userAnswerJson: userAnswerJson || '{}',
            });
        });

        console.log('[DEBUG] Collected answers:', JSON.stringify(answers, null, 2));
        return answers;
    }

    function submitExam(force = false) {
        const submitBtn = document.querySelector('.btn-primary');
        submitBtn.disabled = true;
        submitBtn.textContent = '正在提交...';
        const answers = collectAnswers();
        const totalQuestions = answers.length;

        function isAnswerEmpty(answer) {
            const type = answer.questionType;
            const json = answer.userAnswerJson;

            if (!json) return true;

            try {
                const parsed = JSON.parse(json);
                if (type === 'SINGLE' || type === 'FILL' || type === 'SHORT') {
                    return !parsed.hasOwnProperty('answer') || String(parsed.answer).trim() === '';
                } else if (type === 'MULTI') {
                    return !parsed.answers || parsed.answers.length === 0;
                } else if (type === 'DRAWING') {
                    return !parsed.imageUrls || parsed.imageUrls.length === 0;
                }
            } catch (e) {
                return true;
            }
            return false;
        }

        const unansweredQuestions = answers.filter(isAnswerEmpty).length;

        let confirmationMessage = '确定要提交试卷吗？';
        if (unansweredQuestions > 0) {
            confirmationMessage = '您有题目未作答，确定要提交吗？';
        }

        if (!force && !confirm(confirmationMessage)) {
            submitBtn.disabled = false;
            submitBtn.textContent = '提交试卷';
            return;
        }

        const payload = { answers: answers };

        console.log('Submitting to URL:', `${window.contextPath}/exam/attempt/${attemptId}/submit`);
        console.log('Submitting payload:', JSON.stringify(payload, null, 2));

        fetch(`${window.contextPath}/exam/attempt/${attemptId}/submit`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        }).then(response => {
            console.log('Received response:', response);
            if (response.ok) {
                return response.text().then(text => {
                    console.log('Response text:', text);
                    if (text === 'SUBMITTED') {
                        console.log('Submission successful, redirecting...');
                        window.location.href = `${window.contextPath}/exam/submit-success`;
                    } else {
                        console.error('Submission failed: Unexpected response text:', text);
                        alert('Submission failed. Please try again.');
                    }
                });
            } else {
                console.error('Submit failed with status:', response.status);
                alert('Submit failed. Please check the console for details.');
            }
        }).catch(error => {
            console.error('Submit fetch error:', error);
            alert('An error occurred during submission. Please check the console for details.');
        });
    }

    // Make submitExam globally accessible
    window.submitExam = submitExam;

    // Fallback auto submit function
    function fallbackAutoSubmit() {
        console.log('Executing fallback auto submit...');
        const answers = collectAnswers();
        const payload = { answers: answers };
        
        console.log('Submitting to URL:', `${window.contextPath}/exam/attempt/${attemptId}/submit`);
        console.log('Submitting payload:', JSON.stringify(payload, null, 2));

        fetch(`${window.contextPath}/exam/attempt/${attemptId}/submit`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        }).then(response => {
            console.log('Received response:', response);
            if (response.ok) {
                return response.text().then(text => {
                    console.log('Response text:', text);
                    if (text === 'SUBMITTED') {
                        console.log('Submission successful, redirecting...');
                        window.location.href = `${window.contextPath}/exam/submit-success`;
                    } else {
                        console.error('Submission failed: Unexpected response text:', text);
                        alert('Submission failed. Please try again.');
                    }
                });
            } else {
                console.error('Fallback auto submit failed with status:', response.status);
                alert('Fallback auto submit failed. Please check the console for details.');
            }
        }).catch(error => {
            console.error('Fallback auto submit fetch error:', error);
            alert('An error occurred during submission. Please check the console for details.');
        });
    }

    // Anti-cheat logic
    document.addEventListener('visibilitychange', () => {
        if (document.hidden) {
            fetch(`/exam/attempt/${attemptId}/log-invigilate`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ eventType: 'SWITCH_SCREEN', eventDetail: 'User switched to another tab or window.' })
            });
        }
    });
});

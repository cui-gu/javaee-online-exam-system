<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ include file="includes/header.jspf" %>

<%-- 假设后端已经将JSON字符串解析并放入名为 stats 的Map或Java对象中 --%>
<div class="container profile-page">

    <!-- 用户基本信息 -->
    <!-- 用户基本信息 -->
    <div class="card profile-header">
        <!-- 左侧照片区域 (新样式) -->
        <div class="avatar-new-style">
            <div class="relative w-32 h-32 mx-auto mb-4">
                <img src="https://picsum.photos/seed/${currentUser.id}/200/200"
                     alt="${student.realName}照片"
                     class="w-full h-full object-cover rounded-full border-4 border-white shadow-md">
                <div class="absolute bottom-0 right-0 w-8 h-8 bg-success rounded-full border-2 border-white d-flex align-items-center justify-center">
                    <i class="fa fa-check text-white text-xs"></i>
                </div>
            </div>
        </div>
        <!-- 右侧信息区域 -->
        <div class="profile-info">
            <h2>${not empty student.realName ? student.realName : '未设置姓名'}</h2>
            <p>学号: ${currentUser.username} | 等级: <span class="badge">${currentUser.level}</span> | 班级: ${student.grade}</p>
            <p>上次活跃: <fmt:formatDate value="${stats.last_active_date}" pattern="yyyy-MM-dd"/></p>
        </div>
    </div>
    <!-- 学习统计数据卡片 -->
    <div class="stats-grid">
        <div class="card stat-card">
            <h4>平均成绩</h4>
            <p><fmt:formatNumber value="${stats.average_score}" maxFractionDigits="1"/></p>
        </div>
        <div class="card stat-card">
            <h4>总学习时长</h4>
            <p>${stats.total_study_time_hours} <span class="unit">小时</span></p>
        </div>
        <div class="card stat-card">
            <h4>完成课程</h4>
            <p>${stats.completed_courses}</p>
        </div>
        <div class="card stat-card">
            <h4>迟交次数</h4>
            <p>${stats.late_submissions}</p>
        </div>
    </div>

    <!-- 可视化图表 -->
    <div class="charts-grid">
        <div class="card chart-container">
            <h3>出勤率</h3>
            <div class="chart-wrapper">
                <canvas id="attendanceChart"></canvas>
            </div>
        </div>
        <div class="card chart-container">
            <h3>学习活动概览</h3>
            <div class="chart-wrapper">
                <canvas id="activityChart"></canvas>
            </div>
        </div>
    </div>

</div>

<style>
    .profile-page { --chart-height: 280px; }
    .profile-header { display: flex; align-items: center; gap: 2rem; padding: 2rem; margin-bottom: 1.5rem; }
    .avatar img { width: 100px; height: 100px; border-radius: 50%; object-fit: cover; border: 4px solid #fff; box-shadow: 0 4px 12px rgba(0,0,0,0.1); }
    .profile-info h2 { margin: 0; font-size: 2em; }
    .profile-info p { margin: 0.5rem 0 0; color: var(--muted); }
    
    .stats-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 1.5rem; margin-bottom: 1.5rem; }
    .stat-card { text-align: center; padding: 1.5rem; }
    .stat-card h4 { margin: 0 0 0.5rem; color: var(--muted); font-weight: 500; }
    .stat-card p { font-size: 2.5rem; font-weight: 600; color: var(--primary); margin: 0; }
    .stat-card .unit { font-size: 1rem; color: var(--muted); }

    .charts-grid { display: grid; grid-template-columns: 1fr 2fr; gap: 1.5rem; margin-bottom: 2rem; }
    .chart-container { padding: 1.5rem; }
    .chart-container h3 { margin-top: 0; text-align: center; }
    .chart-wrapper { position: relative; height: var(--chart-height); }


    @media (max-width: 992px) { .charts-grid { grid-template-columns: 1fr; } }
    @media (max-width: 768px) { .profile-header { flex-direction: column; text-align: center; } }
</style>

<script src="https://cdn.bootcdn.net/ajax/libs/Chart.js/4.4.0/chart.umd.min.js"></script>
<script>
    // 将JSP数据安全地传递给JavaScript
    const statsData = {
        attendance_rate: parseFloat('${stats.attendance_rate}'),
        completed_courses: parseInt('${stats.completed_courses}', 10),
        total_exams_taken: parseInt('${stats.total_exams_taken}', 10),
        assignments_submitted: parseInt('${stats.assignments_submitted}', 10)
    };

    document.addEventListener('DOMContentLoaded', function () {
        // 1. 出勤率甜甜圈图
        const attendanceCtx = document.getElementById('attendanceChart').getContext('2d');
        const attendanceRate = statsData.attendance_rate * 100;
        new Chart(attendanceCtx, {
            type: 'doughnut',
            data: {
                labels: ['出勤', '缺勤'],
                datasets: [{
                    data: [attendanceRate, 100 - attendanceRate],
                    backgroundColor: ['#36a2eb', '#e5e5e5'],
                    borderColor: '#fff',
                    borderWidth: 2
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                cutout: '70%',
                plugins: {
                    legend: { display: false },
                    tooltip: { enabled: false }
                }
            }
        });

        // 2. 学习活动概览条形图
        const activityCtx = document.getElementById('activityChart').getContext('2d');
        new Chart(activityCtx, {
            type: 'bar',
            data: {
                labels: ['完成课程', '参加考试', '提交作业'],
                datasets: [{
                    label: '活动数量',
                    data: [
                        statsData.completed_courses,
                        statsData.total_exams_taken,
                        statsData.assignments_submitted
                    ],
                    backgroundColor: ['#ffcd56', '#ff6384', '#4bc0c0'],
                    borderRadius: 4
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                indexAxis: 'y',
                scales: {
                    x: { beginAtZero: true }
                },
                plugins: {
                    legend: { display: false }
                }
            }
        });
    });
</script>

<%@ include file="includes/footer.jspf" %>

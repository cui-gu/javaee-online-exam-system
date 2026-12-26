<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ include file="includes/header.jspf" %>

<div class="container analysis-page">
    <div class="card page-header">
        <h2>学情分析</h2>
        <p>通过可视化的图表和数据，追踪您在历次考试中的表现和进步。</p>
    </div>

    <c:choose>
        <c:when test="${not empty examHistory and examHistory.size() > 0}">
            <div class="analysis-grid">
                <!-- 左侧：图表 -->
                <div class="card chart-container">
                    <h3>成绩进步曲线</h3>
                    <div class="chart-wrapper">
                        <canvas id="progress-chart"></canvas>
                    </div>
                </div>

                <!-- 新增：知识点薄弱环节 -->
                <div class="card table-card">
                    <h3>知识点薄弱环节</h3>
                    <c:choose>
                        <c:when test="${not empty errorRates}">
                            <table class="overview-table">
                                <thead>
                                    <tr>
                                        <th>知识板块</th>
                                        <th>总题数</th>
                                        <th>错误数</th>
                                        <th>错误率</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="rate" items="${errorRates}">
                                        <c:if test="${rate.totalQuestions > 0}">
                                            <tr>
                                                <td>${rate.category}</td>
                                                <td>${rate.totalQuestions}</td>
                                                <td>${rate.incorrectQuestions}</td>
                                                <td>
                                                    <fmt:formatNumber value="${rate.incorrectQuestions / rate.totalQuestions * 100}" maxFractionDigits="1"/>%
                                                </td>
                                            </tr>
                                        </c:if>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </c:when>
                        <c:otherwise>
                            <p>暂无足够数据分析薄弱环节。</p>
                        </c:otherwise>
                    </c:choose>
                </div>

                <!-- 右侧：数据概览和列表 -->
                <div class="data-container">
                    <div class="stats-grid">
                        <div class="card stat-card">
                            <h4>最高分</h4>
                            <p><fmt:formatNumber value="${stats.maxScore}" maxFractionDigits="1"/></p>
                        </div>
                        <div class="card stat-card">
                            <h4>平均分</h4>
                            <p><fmt:formatNumber value="${stats.avgScore}" maxFractionDigits="1"/></p>
                        </div>
                        <div class="card stat-card">
                            <h4>最低分</h4>
                            <p><fmt:formatNumber value="${stats.minScore}" maxFractionDigits="1"/></p>
                        </div>
                    </div>

                    <div class="card table-card">
                        <h3>近期考试概览</h3>
                        <div class="table-responsive">
                            <table class="overview-table">
                                <thead>
                                    <tr>
                                        <th>考试名称</th>
                                        <th>得分</th>
                                        <th>日期</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="attempt" items="${examHistory}">
                                        <tr>
                                            <td>${attempt.paper.title}</td>
                                            <td><fmt:formatNumber value="${attempt.totalScore}" maxFractionDigits="1"/></td>
                                            <td>
                                                <c:if test="${not empty attempt.submitTime}">
                                                    <fmt:formatDate value="${attempt.submitTimeAsDate}" pattern="yyyy-MM-dd"/>
                                                </c:if>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </div>
        </c:when>
        <c:otherwise>
            <div class="card no-data-card">
                <p>暂无足够的考试数据以生成学情分析报告。</p>
                <a href="${pageContext.request.contextPath}/exam/list" class="btn">参加一场考试</a>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<style>
    .analysis-page .page-header { margin-bottom: 1.5rem; }
    .analysis-grid { display: grid; grid-template-columns: 2fr 1fr; gap: 1.5rem; }

    .chart-container { padding: 1.5rem; }
    .chart-container h3 { margin-top: 0; text-align: center; }
    .chart-wrapper { position: relative; height: 400px; }

    .data-container { display: flex; flex-direction: column; gap: 1.5rem; }
    .stats-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 1rem; }
    .stat-card { text-align: center; padding: 1rem; }
    .stat-card h4 { margin: 0 0 0.5rem; color: var(--muted); font-weight: 500; }
    .stat-card p { font-size: 1.8rem; font-weight: 600; color: var(--primary); margin: 0; }

    .table-card { padding: 1.5rem; flex-grow: 1; }
    .table-card h3 { margin-top: 0; }
    .table-responsive { overflow-x: auto; }
    .overview-table { width: 100%; border-collapse: collapse; }
    .overview-table th, .overview-table td { padding: 0.75rem; text-align: left; border-bottom: 1px solid var(--border-color); }
    .overview-table th { background-color: var(--bg-alt); }

    .no-data-card { text-align: center; padding: 4rem 2rem; }
    .no-data-card p { font-size: 1.1rem; color: var(--muted); margin-bottom: 1.5rem; }

    @media (max-width: 992px) { .analysis-grid { grid-template-columns: 1fr; } }
</style>

<script src="https://cdn.bootcdn.net/ajax/libs/Chart.js/4.4.0/chart.umd.min.js"></script>
<script>
    document.addEventListener("DOMContentLoaded", function() {
        const examHistoryData = <c:out value='${examHistoryJson}' escapeXml='false' default='[]'/>;

        if (examHistoryData && examHistoryData.length > 0) {
            const labels = examHistoryData.map(attempt => attempt.paper.title).reverse();
            const scores = examHistoryData.map(attempt => attempt.totalScore).reverse();

            const ctx = document.getElementById('progress-chart').getContext('2d');
            new Chart(ctx, {
                type: 'line',
                data: {
                    labels: labels,
                    datasets: [{
                        label: '考试得分',
                        data: scores,
                        fill: true,
                        backgroundColor: 'rgba(75, 192, 192, 0.2)',
                        borderColor: 'rgb(75, 192, 192)',
                        tension: 0.2,
                        pointBackgroundColor: 'rgb(75, 192, 192)',
                        pointRadius: 4
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    scales: {
                        y: {
                            beginAtZero: true,
                            suggestedMax: 100
                        }
                    },
                    plugins: {
                        legend: { display: false }
                    }
                }
            });
        }
    });
</script>

<%@ include file="includes/footer.jspf" %>

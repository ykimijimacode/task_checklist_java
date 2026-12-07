<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<%@ include file="../../layout/top.jsp" %>

<script src="${pageContext.request.contextPath}/js/task-calendar.bundle.js"></script>

<div class="p-6">
    <h2 class="text-2xl font-bold mb-4">
        タスクカレンダー
    </h2>

    <div id="calendar"></div>
</div>

<%@ include file="_task_calendar_form.jsp" %>

<%@ include file="../../layout/bottom.jsp" %>

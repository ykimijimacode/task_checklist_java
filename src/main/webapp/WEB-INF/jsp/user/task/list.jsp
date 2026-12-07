<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="common" tagdir="/WEB-INF/tags/common" %>

<%@ include file="/WEB-INF/jsp/layout/top.jsp" %>

<script src="${pageContext.request.contextPath}/js/task-list.js" data-context-path="${pageContext.request.contextPath}" defer>
</script>

<%-- 検索フォーム --%>

<form id="searchForm" action="${pageContext.request.contextPath}/user/task/list" method="get">
    <div class="w-full flex justify-between items-center mb-3 mt-1 p-8">
        <h3 class="text-lg font-semibold text-slate-800 pl-4">タスク一覧</h3>
        <div class="flex gap-2">
            <input type="text" id="title" name="title" class="h-10 px-3 border rounded text-sm form-input" placeholder="タイトル..." value="<c:out value='${title}'/>" />
            <input type="date" id="date_from" name="date_from" class="h-10 px-3 border rounded text-sm form-input" value="<c:out value='${dateFrom}'/>" />
            <div class="flex items-center h-10 text-sm">～</div>
            <input type="date" id="date_to" name="date_to" class="h-10 px-3 border rounded text-sm form-input" value="<c:out value='${dateTo}'/>" />
            <select id="completed" name="completed" class="h-10 px-3 border rounded text-sm form-input">
                <option value="" ${empty completed ? 'selected' : ''}></option>
                <option value="true" ${completed == true ? 'selected' : ''}>完了</option>
                <option value="false" ${completed == false ? 'selected' : ''}>未完了</option>
            </select>
            <button type="button" id="searchButton" name="searchButton" class="px-4 py-2 bg-slate-800 text-white rounded">検索</button>
        </div>
    </div>
</form>
<%-- タスク一覧 --%>
<common:table>

    <jsp:attribute name="header">
        <common:tableHeader>タイトル</common:tableHeader>
        <common:tableHeader>日付</common:tableHeader>
        <common:tableHeader>開始</common:tableHeader>
        <common:tableHeader>終了</common:tableHeader>
        <common:tableHeader>完了</common:tableHeader>
    </jsp:attribute>

    <jsp:attribute name="rows">

        <c:forEach var="task" items="${tasks}">

            <common:tableRow func="openTaskDetail(${task.id})" className="font-semibold taskRow" extraAttributes="data-task-id='${task.id}'">
                <common:tableCell>
                    <c:out value="${task.title}" />
                </common:tableCell>

                <common:tableCell>
                    ${task.taskDate}
                </common:tableCell>

                <common:tableCell>
                    ${task.startTime}
                </common:tableCell>

                <common:tableCell>
                    ${task.dueTime}
                </common:tableCell>

                <common:tableCell>
                    <%-- 完了アイコン --%>
                    <button type="button" class="task-complete-icon p-0 m-0 bg-transparent border-none shadow-none cursor-pointer focus:outline-none focus:ring-2 focus:ring-ring rounded" data-task-id="${task.id}" aria-label="完了状態を切り替える">

                        <img src="${pageContext.request.contextPath}/images/${task.completed ? 'check.svg' : 'cross.svg'}" alt="" width="16" height="16">
                    </button>

                    <%-- スイッチ --%>
                    <button type="button" role="switch" aria-checked="${task.completed}" data-state="${task.completed ? 'checked' : 'unchecked'}" class="task-complete-switch peer inline-flex h-5 w-9 shrink-0 cursor-pointer items-center rounded-full border-2 border-transparent shadow-sm transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-slate-950 focus-visible:ring-offset-2 ${task.completed ? 'bg-slate-900' : 'bg-input'}" data-task-id="${task.id}">

                        <span class="task-complete-thumb pointer-events-none block h-4 w-4 min-w-[17px] rounded-full bg-white shadow-lg transition-transform translate-x-${task.completed ? '0' : '[-16px]'}">
                        </span>
                    </button>
                </common:tableCell>

            </common:tableRow>

        </c:forEach>

    </jsp:attribute>

</common:table>

<%-- ページネーション --%>
<%@ include file="/WEB-INF/jsp/common/pagination.jsp" %>

<%-- タスク詳細モーダル --%>
<%@ include file="./dialog.jsp" %>

<%@ include file="/WEB-INF/jsp/layout/bottom.jsp" %>

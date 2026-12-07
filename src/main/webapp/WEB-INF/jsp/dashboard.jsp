<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<jsp:include page="/WEB-INF/jsp/layout/top.jsp" />
<%-- 今日のタスク --%>
<div class="p-6 max-w-3xl space-y-6">
    <div class="rounded-xl border bg-[hsl(var(--card))] text-card-foreground shadow">
        <h2 class="mb-3 text-sm font-medium text-muted-foreground text-[hsl(var(--muted-foreground))]">
            今日のタスク
        </h2>
        <c:choose>
            <c:when test="${not empty dashboard.todayTasks}">
                <ul class="space-y-2">
                    <c:forEach var="task" items="${dashboard.todayTasks}">
                        <li class="flex items-center gap-3 rounded-md px-2 py-1 border-l-4
                        ${task.isOverdue
                        ? 'border-red-500 bg-red-50'
                        : 'hover:bg-[hsl(var(--muted))]'}">

                            <span class="w-16 text-xs text-muted-foreground text-[hsl(var(--muted-foreground))]">⏰
                                <c:out value="${task.dueTime}" />
                            </span>
                            <span class="text-sm">
                                <c:out value="${task.title}" />
                            </span>
                            <c:if test="${task.isOverdue}">
                                <span class="ml-auto text-xs text-red-600 font-medium">
                                    期限超過
                                </span>
                            </c:if>
                        </li>
                    </c:forEach>
                </ul>
            </c:when>
            <c:otherwise>
                <p class="text-sm text-muted-foreground text-[hsl(var(--muted-foreground))]">
                    今日のタスクはありません。
                </p>
            </c:otherwise>
        </c:choose>
    </div>

    <%-- 期限超過タスク --%>
    <c:if test="${dashboard.overdueCount > 0}">
        <div class="rounded-xl border bg-[hsl(var(--card))] text-card-foreground shadow">
            <h2 class="mb-3 text-sm font-medium text-muted-foreground text-[hsl(var(--muted-foreground))]">
                期限超過
            </h2>
            <ul class="space-y-2">
                <c:forEach var="task" items="${dashboard.overdueTasks}">
                    <li class="text-sm text-red-600">
                        <c:out value="${task.title}" /> （
                        <c:out value="${task.daysOverdue}" />）
                    </li>
                </c:forEach>
            </ul>

            <%-- 5件を超える場合 --%>
            <c:if test="${dashboard.overdueCount > fn:length(dashboard.overdueTasks)}">
                <p class="mt-2 text-xs text-muted-foreground text-[hsl(var(--muted-foreground))]">
                    他 ${dashboard.overdueCount - fn:length(dashboard.overdueTasks)} 件の期限超過があります
                </p>
            </c:if>
        </div>
    </c:if>

    <%-- 次のリマインド --%>
    <div class="rounded-xl border bg-[hsl(var(--card))] text-card-foreground shadow">
        <h2 class="mb-3 text-sm font-medium text-muted-foreground text-[hsl(var(--muted-foreground))]">
            次のリマインド
        </h2>
        <c:choose>
            <c:when test="${not empty dashboard.nextRemindTime}">
                <p class="text-sm">
                    <c:out value="${dashboard.nextRemindTime}" />
                </p>
            </c:when>
            <c:otherwise>
                <p class="text-sm text-muted-foreground">
                    リマインドは設定されていません
                </p>
            </c:otherwise>
        </c:choose>
    </div>
</div>


<jsp:include page="/WEB-INF/jsp/layout/bottom.jsp" />

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>

<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fn" uri="jakarta.tags.functions"%>
<%@ taglib prefix="common" tagdir="/WEB-INF/tags/common"%>

<%@ include file="/WEB-INF/jsp/layout/top.jsp"%>

<script src="${pageContext.request.contextPath}/js/remind-history-list.js" defer>

</script>
<form id="searchForm" data-context-path="${pageContext.request.contextPath}" action="${pageContext.request.contextPath}/user/remind-history/list" method="get">

    <div class="w-full flex justify-between items-center mb-3 mt-1 p-8">

        <h3 class="text-lg font-semibold text-slate-800 pl-4">リマインド一覧</h3>

        <div class="flex gap-2">

            <input type="text" id="subject" name="subject" class="h-10 px-3 border rounded text-sm form-input" placeholder="タイトル..." value="<c:out value='${subject}'/>" />

            <div class="flex gap-2">

                <input type="date" id="date_from" name="date_from" class="h-10 px-3 border rounded text-sm form-input" value="<c:out value='${dateFrom}'/>" />

                <div class="flex items-center h-10 text-sm">～</div>

                <input type="date" id="date_to" name="date_to" class="h-10 px-3 border rounded text-sm form-input" value="<c:out value='${dateTo}'/>" />

            </div>

            <button type="button" id="searchButton" class="px-4 py-2 bg-slate-800 text-white rounded">検索</button>

        </div>
    </div>

</form>

<%-- リマインド履歴一覧 --%>
<common:table>

    <jsp:attribute name="header">
        <common:tableHeader>タイトル</common:tableHeader>
        <common:tableHeader>送信日時</common:tableHeader>
    </jsp:attribute>

    <jsp:attribute name="rows">

        <c:forEach var="history" items="${histories}">

            <common:tableRow func="openDetail(${history.id})" className="font-semibold listRow" extraAttributes="data-id='${history.id}'">

                <common:tableCell>
                    <span class="font-semibold">
                        <c:out value="${history.subject}" />
                    </span>
                </common:tableCell>

                <common:tableCell>
                    <c:out value="${fn:replace(history.sentAt, 'T', ' ')}" />
                </common:tableCell>

            </common:tableRow>

        </c:forEach>

    </jsp:attribute>

</common:table>

<%@ include file="/WEB-INF/jsp/common/pagination.jsp"%>

<%-- 詳細モーダル --%>
<%@ include file="./_detail_dialog.jsp"%>

<%@ include file="/WEB-INF/jsp/layout/bottom.jsp"%>

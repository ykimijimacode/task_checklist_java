<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="common" tagdir="/WEB-INF/tags/common"%>

<%@ include file="/WEB-INF/jsp/layout/top.jsp"%>

<script src="${pageContext.request.contextPath}/js/admin/user-list.js"></script>
<script src="${pageContext.request.contextPath}/js/admin/delete-modal.js"></script>

<form id="searchForm" action="${pageContext.request.contextPath}/admin/user/list" method="get">
    <div class="w-full flex justify-between items-center mb-3 mt-1 p-8">
        <h3 class="text-lg font-semibold text-slate-800 pl-4">ユーザー一覧</h3>
        <div class="flex gap-2">
            <input type="text" id="name" name="name" class="h-10 px-3 border rounded text-sm form-input" placeholder="名前..." value="<c:out value='${name}'/>" />
            <button type="button" id="searchButton" name="searchButton" class="px-4 py-2 bg-slate-800 text-white rounded">検索</button>

            <button type="button" id="newButton" data-url="${pageContext.request.contextPath}/admin/user/new" class="px-4 py-2 bg-slate-800 text-white rounded">新規作成</button>
        </div>
    </div>
</form>

<%-- ユーザー一覧 --%>
<common:table>
    <jsp:attribute name="header">
        <common:tableHeader>ID</common:tableHeader>
        <common:tableHeader>名前</common:tableHeader>
        <common:tableHeader>Email</common:tableHeader>
        <common:tableHeader>権限</common:tableHeader>
        <common:tableHeader>削除</common:tableHeader>
    </jsp:attribute>

    <jsp:attribute name="rows">
        <c:forEach var="user" items="${users}">
            <common:tableRow href="${pageContext.request.contextPath}/admin/user/edit?id=${user.id}">
                <common:tableCell>
                    <span class="font-semibold">${user.id}</span>
                </common:tableCell>
                <common:tableCell>${user.name}</common:tableCell>
                <common:tableCell>${user.email}</common:tableCell>
                <common:tableCell>${user.role}</common:tableCell>
                <td class="text-slate-700">
                    <button type="button" class="deleteModalOpen" data-user-id="${user.id}" aria-label="ユーザーを削除">


                        <img src="${pageContext.request.contextPath}/images/delete.svg" alt="" width="21" height="21">
                    </button>
                </td>
            </common:tableRow>
        </c:forEach>
    </jsp:attribute>
</common:table>

<%@ include file="_delete_modal.jsp"%>

<%@ include file="/WEB-INF/jsp/common/pagination.jsp"%>

<%@ include file="/WEB-INF/jsp/layout/bottom.jsp"%>

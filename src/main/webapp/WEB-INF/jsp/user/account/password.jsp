<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<%@ include file="/WEB-INF/jsp/layout/top.jsp" %>

<div class="max-w-md mx-auto p-6">
    <h1 class="text-2xl font-semibold mb-6">パスワード変更</h1>

    <form:form modelAttribute="user" method="post" action="${pageContext.request.contextPath}/user/account/password" cssClass="bg-white border rounded-lg shadow p-6 space-y-4">

        <%-- 現在のパスワード --%>
        <div>
            <label for="currentPassword" class="block text-sm text-gray-600 mb-1">
                現在のパスワード
            </label>
            <form:password path="currentPassword" id="currentPassword" cssClass="w-full border rounded px-3 py-2" />
            <form:errors path="currentPassword" cssClass="text-xs text-red-500 mt-1" />
        </div>

        <%-- 新しいパスワード --%>
        <div>
            <label for="newPassword" class="block text-sm text-gray-600 mb-1">
                新しいパスワード
            </label>
            <form:password path="newPassword" id="newPassword" cssClass="w-full border rounded px-3 py-2" />
            <form:errors path="newPassword" cssClass="text-xs text-red-500 mt-1" />
        </div>

        <%-- 新しいパスワード（確認） --%>
        <div>
            <label for="newPasswordConfirm" class="block text-sm text-gray-600 mb-1">
                新しいパスワード（確認）
            </label>
            <form:password path="newPasswordConfirm" id="newPasswordConfirm" cssClass="w-full border rounded px-3 py-2" />
            <form:errors path="newPasswordConfirm" cssClass="text-xs text-red-500 mt-1" />
        </div>

        <div class="flex justify-end gap-2 pt-4">
            <a href="${pageContext.request.contextPath}/user/account" class="px-4 py-2 border rounded hover:bg-gray-50">
                キャンセル
            </a>

            <button type="submit" class="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700">
                変更する
            </button>
        </div>

    </form:form>
</div>

<%@ include file="/WEB-INF/jsp/layout/bottom.jsp" %>

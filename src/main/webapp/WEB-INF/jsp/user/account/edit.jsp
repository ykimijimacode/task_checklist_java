<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<%@ include file="/WEB-INF/jsp/layout/top.jsp" %>

<div class="max-w-3xl mx-auto p-6">
    <h1 class="text-2xl font-semibold mb-6">アカウント編集</h1>

    <form:form modelAttribute="user" method="post" action="${pageContext.request.contextPath}/user/account/update" cssClass="bg-white rounded-lg shadow border p-6 space-y-8">

        <%-- 基本情報 --%>
        <section class="space-y-4">
            <h2 class="text-lg font-medium">基本情報</h2>

            <div>
                <label for="name" class="block text-sm text-gray-600 mb-1">
                    名前
                </label>
                <form:input path="name" id="name" maxlength="255" cssClass="w-full border rounded px-3 py-2" />
                <form:errors path="name" cssClass="text-xs text-red-500 mt-1" />
            </div>
        </section>

        <%-- リマインド設定 --%>
        <section class="space-y-4">
            <h2 class="text-lg font-medium">リマインド設定</h2>

            <div>
                <label class="flex items-center gap-2 text-sm">
                    <form:checkbox path="remindEnabled" cssClass="rounded border-gray-300" />
                    個別リマインドを有効にする
                </label>
            </div>

            <div>
                <label for="remindMinutesAgo" class="block text-sm text-gray-600 mb-1">
                    個別リマインド時間（分前）
                </label>
                <form:input path="remindMinutesAgo" id="remindMinutesAgo" type="number" min="0" max="300" cssClass="w-full border rounded px-3 py-2" />
                <form:errors path="remindMinutesAgo" cssClass="text-xs text-red-500 mt-1" />
            </div>

            <div>
                <label class="flex items-center gap-2 text-sm">
                    <form:checkbox path="bulkRemindEnabled" cssClass="rounded border-gray-300" />
                    一括リマインドを有効にする
                </label>
            </div>

            <div>
                <label for="bulkRemindTime" class="block text-sm text-gray-600 mb-1">
                    一括リマインド時間
                </label>
                <form:input path="bulkRemindTime" id="bulkRemindTime" type="time" cssClass="w-full border rounded px-3 py-2" />
                <form:errors path="bulkRemindTime" cssClass="text-xs text-red-500 mt-1" />
            </div>
        </section>

        <%-- 操作ボタン --%>
        <div class="flex justify-end gap-2 mb-0">
            <a href="${pageContext.request.contextPath}/user/account" class="inline-flex items-center justify-center border rounded px-4 py-2 text-sm hover:bg-gray-50">
                キャンセル
            </a>

            <button type="submit" class="inline-flex items-center justify-center rounded px-4 py-2 text-sm bg-slate-900 text-white hover:bg-slate-700">
                保存
            </button>
        </div>
    </form:form>
</div>

<%@ include file="/WEB-INF/jsp/layout/bottom.jsp" %>

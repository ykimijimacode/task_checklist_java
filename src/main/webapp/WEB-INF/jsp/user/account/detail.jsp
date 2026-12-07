<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<%@ include file="/WEB-INF/jsp/layout/top.jsp" %>

<div class="max-w-3xl mx-auto p-6">

    <h1 class="text-2xl font-semibold mb-6">
        アカウント情報
    </h1>

    <div class="bg-white rounded-lg shadow border p-6 space-y-8">

        <%-- 基本情報 --%>
        <section>
            <h2 class="text-lg font-medium mb-4">基本情報</h2>

            <div class="grid grid-cols-3 gap-y-3 text-sm">
                <div class="text-gray-500">名前</div>
                <div class="col-span-2 font-medium">
                    <c:out value="${user.name}" />
                </div>

                <div class="text-gray-500">メール</div>
                <div class="col-span-2 font-medium">
                    <c:out value="${user.email}" />
                </div>

                <div class="text-gray-500">権限</div>
                <div class="col-span-2 font-medium">
                    <c:out value="${user.role}" />
                </div>
            </div>
        </section>

        <%-- リマインド設定 --%>
        <section>
            <h2 class="text-lg font-medium mb-4">リマインド設定</h2>

            <div class="grid grid-cols-3 gap-y-3 text-sm">
                <div class="text-gray-500">個別リマインド</div>
                <div class="col-span-2 font-medium">
                    <c:choose>
                        <c:when test="${user.remindEnabled}">有効</c:when>
                        <c:otherwise>無効</c:otherwise>
                    </c:choose>
                </div>

                <div class="text-gray-500">個別リマインド時間（分前）</div>
                <div class="col-span-2 font-medium">
                    <c:out value="${user.remindMinutesAgo}" default="0" /> 分前
                </div>

                <div class="text-gray-500">一括リマインド</div>
                <div class="col-span-2 font-medium">
                    <c:choose>
                        <c:when test="${user.bulkRemindEnabled}">有効</c:when>
                        <c:otherwise>無効</c:otherwise>
                    </c:choose>
                </div>

                <div class="text-gray-500">一括リマインド時間</div>
                <div class="col-span-2 font-medium">
                    <c:out value="${user.bulkRemindTime}" default="-" />
                </div>
            </div>
        </section>

        <div class="flex justify-end gap-2">
            <a href="${pageContext.request.contextPath}/user/account/password" class="px-4 py-2 border border-gray-300 rounded hover:bg-gray-100">
                パスワード変更
            </a>

            <a href="${pageContext.request.contextPath}/user/account/edit" class="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700">
                編集
            </a>
        </div>

    </div>
</div>

<%@ include file="/WEB-INF/jsp/layout/bottom.jsp" %>

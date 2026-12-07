<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<form:form modelAttribute="userForm" action="${pageContext.request.contextPath}/admin/user/${empty userForm.id ? 'create' : 'update'}" method="post" class="bg-white rounded-lg shadow border p-6 space-y-8">

    <%-- CSRF対策 --%>
    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">

    <div class="p-6 pt-0 space-y-6">
        <%-- ID（編集時のみ表示） --%>
        <c:if test="${not empty userForm.id}">
            <div>
                <label class="block text-sm font-medium mb-2">ID</label>
                <p class="text-slate-700">${userForm.id}</p>
                <input type="hidden" name="id" value="${userForm.id}">
                <form:hidden path="id" />
            </div>
        </c:if>

        <%-- 名前 --%>
        <div class="space-y-2">
            <label for="name" class="block text-sm font-medium mb-2">名前</label>
            <input type="text" id="name" name="name" value="<c:out value='${userForm.name}'/>" class="form-input w-full" required>
            <form:errors path="name" cssClass="text-xs text-red-500 mt-1" />
        </div>

        <%-- メールアドレス --%>
        <div>
            <label for="email" class="block text-sm font-medium mb-2">メールアドレス</label>
            <input type="email" id="email" name="email" value="<c:out value='${userForm.email}'/>" class="form-input w-full" required>
            <form:errors path="email" cssClass="text-xs text-red-500 mt-1" />
        </div>

        <%-- パスワード（新規登録時のみ） --%>
        <c:if test="${empty userForm.id}">
            <div>
                <label for="password" class="block text-sm font-medium mb-2">パスワード</label>
                <input type="password" id="password" name="password" class="form-input w-full" required>
                <form:errors path="password" cssClass="text-xs text-red-500 mt-1" />
            </div>
        </c:if>

        <%-- 権限 --%>
        <div>
            <label for="role" class="block text-sm font-medium mb-2">ロール</label>
            <select id="role" name="role" class="form-input w-full font-medium">
                <option value="user" ${userForm.role == 'user' ? 'selected' : ''}>ユーザー</option>
                <option value="admin" ${userForm.role == 'admin' ? 'selected' : ''}>管理者</option>
            </select>
            <form:errors path="role" cssClass="text-xs text-red-500 mt-1" />
        </div>

        <%-- ボタン --%>
        <div class="flex justify-end gap-2 pt-4">
            <button type="button" onclick="location.href='${pageContext.request.contextPath}/admin/user/list'" class="form-button form-button-outline">
                キャンセル
            </button>

            <button type="submit" class="form-button form-button-primary">
                保存
            </button>
        </div>

        <c:if test="${not empty userForm.id}">
            <script src="${pageContext.request.contextPath}/js/admin/delete-modal.js"></script>
            <div class="border-t pt-4">
                <button type="button" id="deleteModalOpen" class="deleteModalOpen bg-red-600 hover:bg-red-700 text-white px-4 py-2 rounded text-sm h-9" data-user-id="${userForm.id}">
                    ユーザーを削除
                </button>

            </div>
        </c:if>
    </div>

</form:form>
<%@ include file="_delete_modal.jsp" %>

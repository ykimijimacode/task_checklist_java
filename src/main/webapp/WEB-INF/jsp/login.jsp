<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="ja">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>REMINDER</title>
  <link rel="stylesheet" href="/tailwind.css">
</head>
<body class="min-h-screen bg-gray-100">

  <div class="flex items-center justify-center h-screen bg-gray-100">
    <form method="post" action="${pageContext.request.contextPath}/login" class="bg-white p-8 rounded shadow-md w-full max-w-md">
      <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
      <h2 class="text-2xl mb-6 text-center">Login</h2>
      <c:if test="${not empty error}">
        <div class="text-red-500 text-sm mt-2 mb-6">{error}</div>
      </c:if>
      <c:if test="${not empty loginError}">
        <div class="text-center text-red-500 text-sm mt-2 mb-6">${loginError}</div>
      </c:if>
      <c:if test="${param.passwordChanged != null}">
        <p class="text-sm text-green-600 mb-4">
          パスワードを変更しました。新しいパスワードでログインしてください。
        </p>
      </c:if>
      <input type="email" name="username" placeholder="Email" autocomplete="username" value="${loginEmail}" class="w-full p-2 mb-4 border rounded" />
      <input type="password" name="password" placeholder="Password" autocomplete="current-password" class="w-full p-2 mb-4 border rounded" />
      <button type="submit" class="w-full bg-blue-500 text-white py-2 rounded hover:bg-blue-600">
        Login
      </button>
    </form>
  </div>
</body>
</html>

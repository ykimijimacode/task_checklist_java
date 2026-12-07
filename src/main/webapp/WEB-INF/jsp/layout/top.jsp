<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>

<!DOCTYPE html>
<html lang="ja">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="_csrf" content="${_csrf.token}">
    <meta name="_csrf_header" content="${_csrf.headerName}">

    <title>REMINDER</title>
    <link rel="stylesheet" href="/tailwind.css">
</head>
<body class="min-h-screen bg-gray-100">
    <div class="w-full" id="root">
        <!-- ヘッダー -->
        <nav class="w-full bg-blue-500 p-4 flex items-center justify-between">
            <div>
                <h1 class="text-white text-xl font-semibold">REMINDER</h1>
            </div>
            <div class="flex items-center space-x-4">
                <span class="text-white">
                    <sec:authentication property="principal.name" />
                </span>
                <span class="text-2xl" aria-hidden="true"><img src="/images/user.svg" alt="" class="w-8 h-8 mr-2" /></span>
                <i class="UserCircleIcon text-white text-2xl"></i>
            </div>
        </nav>
        <!-- サイドバーとメインコンテンツ -->
        <div class="flex min-h-[calc(100vh-4rem)]">

            <aside class="flex w-64 shrink-0 flex-col bg-gray-800 p-4 text-white">
                <nav aria-label="メインメニュー">
                    <ul class="space-y-2">
                        <sec:authorize access="hasRole('ADMIN')">
                            <li>
                                <div onclick="location.href='/admin/user/list'" class="cursor-pointer flex items-center gap-3 rounded-lg px-3 py-3 hover:bg-gray-700">
                                    <span>ユーザー管理</span>
                                </div>
                            </li>
                        </sec:authorize>

                        <li>
                            <div onclick="location.href='/user/task/calendar'" class="cursor-pointer flex items-center gap-3 rounded-lg px-3 py-3 hover:bg-gray-700">
                                <span>タスク登録</span>
                            </div>
                        </li>

                        <li>
                            <div onclick="location.href='/user/task/list'" class="cursor-pointer flex items-center gap-3 rounded-lg px-3 py-3 hover:bg-gray-700">
                                <span>タスク管理</span>
                            </div>
                        </li>

                        <li>
                            <div onclick="location.href='/user/remind-history/list'" class="cursor-pointer flex items-center gap-3 rounded-lg px-3 py-3 hover:bg-gray-700">
                                <span>リマインド履歴</span>
                            </div>
                        </li>

                    </ul>
                </nav>

                <div class="mt-auto border-t border-gray-700 pt-4">
                    <div onclick="location.href='/user/account'" class="cursor-pointer w-full flex items-center p-2 hover:bg-gray-700">
                        <img src="/images/user.svg" alt="" class="w-5 h-5 mr-2" />
                        アカウント管理
                    </div>

                    <form id="logoutForm" action="${pageContext.request.contextPath}/logout" method="post">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                        <a href="#" onclick="event.preventDefault(); document.getElementById('logoutForm').requestSubmit();" class="w-full flex items-center p-2 text-red-400 hover:bg-gray-700">
                            <i class="fas fa-sign-out-alt mr-7"></i>
                            ログアウト
                        </a>
                    </form>
                </div>
            </aside>

            <!-- 各画面のコンテンツはこの中に入れる -->
            <main class="flex-1 bg-gray-100 w-full h-[calc(100vh-64px)] overflow-y-auto justify-center">

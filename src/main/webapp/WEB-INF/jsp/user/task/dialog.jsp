<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>

<div id="taskDetailOverlay" class="hidden fixed inset-0 z-40 bg-black/50"></div>

<div id="taskDetailModal" role="dialog" class="hidden app-dialog text-left w-[calc(100%-2rem)] max-w-2xl max-h-[80vh] p-0 rounded-lg shadow-xl backdrop:bg-black/50 p-6">

    <%-- ヘッダー --%>
    <div class="flex flex-col space-y-1.5 text-center sm:text-left">
        <h2 id="detailTitle" class="text-lg font-semibold leading-none tracking-tight"></h2>

        <p class="text-sm">
            作業日時： <span id="detailDate"></span> <span id="detailTime" class="ml-2"></span>
        </p>
    </div>
    <%-- 詳細・メモ・添付ファイル --%>
    <div class="mt-4 flex-1 overflow-y-auto">
        <%-- 詳細 --%>
        <h4 class="font-semibold mb-2">詳細</h4>

        <div id="detailBody" class="whitespace-pre-wrap text-sm"></div>
        <%-- メモ --%>
        <div class="border-t mt-10 pt-2 space-y-6">

            <h4 class="font-semibold mb-2">メモ</h4>

            <div id="memoTabs" class="flex items-center gap-1 mb-0"></div>

            <textarea id="memoBody" class="w-full border rounded p-2 mb-2" rows="4"></textarea>

            <div class="flex">
                <button type="button" id="memoSaveButton" class="text-sm text-slate-600 hover:text-slate-900">保存</button>
            </div>
            <%-- 添付ファイル --%>
            <div class="">

                <h4 class="font-semibold mb-2">添付ファイル</h4>

                <input type="file" id="attachFileInput" class="form-button-file" />

                <ul id="attachList" class="mt-3 space-y-1">
                </ul>

            </div>
        </div>

        <button type="button" id="closeButton" class="absolute right-4 top-4 rounded-sm opacity-70 ring-offset-background transition-opacity hover:opacity-100 focus:outline-none focus:ring-2 focus:ring-ring focus:ring-offset-2 disabled:pointer-events-none data-[state=open]:bg-accent data-[state=open]:text-muted-foreground">
            <img src="${pageContext.request.contextPath}/images/close.svg" alt="" width="16" height="16">
            <span class="sr-only">Close</span>
        </button>
    </div>
</div>

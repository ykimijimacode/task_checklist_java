<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<div id="detailOverlay" class="hidden fixed inset-0 z-40 bg-black/50">
</div>

<div id="remindHistoryDetailModal" role="dialog" class="hidden app-dialog text-left w-[calc(100%-2rem)] max-w-2xl max-h-[80vh] p-0 rounded-lg shadow-xl backdrop:bg-black/50">

    <%-- ヘッダー --%>
    <div class="px-6 pt-6 pb-4 border-b">
        <div class="flex justify-between items-start gap-4">
            <div class="min-w-0">
                <h2 id="detailSubject" class="text-lg font-semibold text-slate-800 break-words"></h2>

                <p class="text-sm text-slate-500 mt-2">
                    送信日時：
                    <span id="detailSentAt"></span>
                </p>
            </div>

            <button type="button" id="remindHistoryDetailClose" class="absolute right-4 top-4 rounded-sm opacity-70 ring-offset-background transition-opacity hover:opacity-100 focus:outline-none focus:ring-2 focus:ring-ring focus:ring-offset-2 disabled:pointer-events-none data-[state=open]:bg-accent data-[state=open]:text-muted-foreground">
                <img src="${pageContext.request.contextPath}/images/close.svg" alt="" width="16" height="16"><span class="sr-only">Close</span></button>


        </div>
    </div>

    <%-- 本文 --%>
    <div class="mt-4 px-6 pb-6 flex-1 overflow-y-auto">
        <h3 class="font-semibold mb-2 text-slate-800">
            本文
        </h3>

        <div id="detailBody" class="whitespace-pre-wrap text-sm text-slate-700"></div>
    </div>

</div>

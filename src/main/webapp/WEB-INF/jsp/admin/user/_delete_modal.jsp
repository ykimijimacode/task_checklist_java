<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>

<dialog id="deleteModal" class="fixed left-1/2 top-1/2 m-0 w-full max-w-lg
           -translate-x-1/2 -translate-y-1/2
           rounded-lg border bg-white p-6 shadow-lg
           backdrop:bg-black/50">
    <button type="button" id="deleteModalX" aria-label="閉じる" class="absolute right-4 top-4 z-50 rounded-sm
               opacity-70 hover:opacity-100">

        <img src="${pageContext.request.contextPath}/images/close.svg" alt="" width="16" height="16">
    </button>

    <div class="relative m-4 rounded-lg bg-white">
        <div class="flex flex-col space-y-1.5 text-center sm:text-left">
            <h2 class="text-lg font-semibold leading-none tracking-tight">本当に削除してよろしいですか？</h2>

            <p class="relative py-4 leading-normal text-slate-600">この操作は元に戻せません。</p>
        </div>
        <div class="flex justify-end gap-2">
            <button type="button" id="deleteModalClose" class="px-4 py-2 rounded border text-sm font-medium ">キャンセル</button>
            <form action="${pageContext.request.contextPath}/admin/user/delete" method="post">

                <input type="hidden" name="id" id="deleteUserId"> <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                <button type="submit" class="bg-green-600 hover:bg-green-700 ml-2 text-white text-sm font-medium ">削除する</button>

            </form>

        </div>
    </div>

</dialog>

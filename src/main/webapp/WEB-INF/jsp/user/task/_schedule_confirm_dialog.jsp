<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<dialog id="scheduleConfirmDialog" class="fixed inset-0 z-50 bg-black/80">

    <div id="" class="fixed left-1/2 top-1/2 z-50
               grid w-full max-w-lg
               -translate-x-1/2 -translate-y-1/2
               gap-4 border bg-white p-6
               shadow-lg sm:rounded-lg">
        <div class="flex flex-col space-y-2 text-center sm:text-left">
            <h2 class="text-lg font-semibold">繰り返し予定の変更</h2>
        </div>

        <div class="gap-1">
            <p class="text-sm text-muted-foreground text-gray-500">
                この予定は繰り返し設定されています。
            </p>
            <p id="confirmDescription" class="text-sm text-muted-foreground text-gray-500"></p>
        </div>
        <div class="grid gap-2">

            <button id="updateSingleButton" type="button" class="form-button w-full rounded-md border px-4 py-2
                           hover:bg-accent bg-black text-white">この予定だけ変更</button>

            <button id="updateScheduleButton" type="button" class="form-button w-full rounded-md border px-4 py-2
                           hover:bg-accent">
                すべての予定を変更
            </button>

        </div>

        <div class="flex flex-col-reverse sm:flex-row
                    sm:justify-end sm:space-x-2">

            <button id="confirmCancelButton" type="button" class="form-button form-button-outline">
                キャンセル
            </button>

        </div>
    </div>
</dialog>

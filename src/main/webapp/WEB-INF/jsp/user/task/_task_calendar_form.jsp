<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<div id="taskSheet" class="fixed inset-0 z-50 hidden">

    <%-- 背景の暗い部分 --%>
    <div id="taskSheetOverlay" class="absolute inset-0 bg-black/30"></div>

    <%-- 右側のフォーム本体 --%>
    <div id="taskSheetContent" class="absolute right-0 top-0 h-full w-[430px]
                max-w-full bg-white shadow-xl
                translate-x-full transition-transform duration-300">

        <div class="flex flex-col gap-4 bg-background p-6 shadow-lg transition ease-in-out text-left h-full overflow-hidden">

            <input type="hidden" id="id" name="id">
            <input type="hidden" id="taskDate" name="taskDate">
            <input type="hidden" id="scheduleId" name="scheduleId">
            <input type="hidden" id="startDate" name=startDate>

            <%-- ヘッダー --%>
            <div class="flex items-center justify-between">
                <div>
                    <h2 id="taskSheetTitle" class="text-lg font-semibold text-foreground">
                        予定の
                        <c:out value="${empty param.id ? '登録' : '更新'}" />
                    </h2>
                    <p id="taskSheetDescription" class="text-sm text-muted-foreground text-gray-500">
                        <c:out value="${param.taskDate}" />
                        の予定を
                        <c:out value="${empty param.id ? '登録' : '更新'}" />
                        します。
                    </p>
                </div>

                <button type="button" id="taskSheetClose" class="right-4 top-4 rounded-sm opacity-70">×</button>
            </div>

            <%-- 入力フォーム --%>
            <div class="overflow-y-auto mt-4 space-y-4">

                <%-- タイトル --%>
                <div class="mb-4">
                    <label for="taskTitle" class="text-sm font-medium leading-none">タイトル</label>
                    <input type="text" id="taskTitle" class="w-full rounded border p-2 form-input" placeholder="タイトル">
                    <p id="titleError" class="text-xs text-red-500 mt-1 hidden"></p>
                </div>

                <%-- 詳細 --%>
                <div class="mb-4">
                    <label for="taskBody" class="text-sm block font-medium"> 詳細 </label>
                    <textarea id="taskBody" rows="4" class="flex min-h-[60px] w-full rounded-md border border-input bg-transparent px-3 py-2 text-base md:text-sm shadow-sm form-input" placeholder="詳細"></textarea>
                </div>

                <%-- 開始時刻 --%>
                <div class="mb-4 grid grid-cols-[96px_1fr] items-center gap-3">
                    <label for="taskStartTime" class="text-sm block font-medium">開始時刻</label>
                    <input type="time" id="taskStartTime" class="rounded border p-2 form-input w-min">
                    <p id="startTimeError" class="col-start-2 text-xs text-red-500 hidden"></p>
                </div>

                <%-- 終日 --%>
                <div class="mb-4 grid grid-cols-[96px_1fr] items-center gap-3">
                    <label for="taskAllDay" class="text-sm block font-medium">終日</label>
                    <div>
                        <input type="checkbox" id="taskAllDay">
                    </div>
                </div>

                <%-- 終了時刻 --%>
                <div class="mb-4 grid grid-cols-[96px_1fr] items-center gap-3">
                    <label for="taskDueTime" class="text-sm block font-medium">終了時刻</label>
                    <input type="time" id="taskDueTime" class="rounded border p-2 form-input w-min">
                    <p id="dueTimeError" class="col-start-2 text-xs text-red-500 hidden"></p>
                </div>

                <%-- リマインダー --%>
                <div class="mb-4 grid grid-cols-[96px_1fr] items-center gap-3">
                    <label for="taskRemindEnabled" class="text-sm block font-medium">個別リマインド<br>有無</label>
                    <div>
                        <input type="checkbox" id="taskRemindEnabled">
                    </div>
                </div>

                <%-- リマインダー時間 --%>
                <div class="mb-4 grid grid-cols-[96px_1fr] items-center gap-3">
                    <label for="taskRemindMinutesBefore" class="text-sm block font-medium">時間前<br>リマインド</label>
                    <select id="taskRemindMinutesBefore" class="rounded border p-2 form-input w-min">
                        <c:forEach begin="1" end="60" var="minute">
                            <option value="${minute}">${minute}分前</option>
                        </c:forEach>
                    </select>
                    <p id="remindMinutesBeforeError" class="col-start-2 text-xs text-red-500 hidden"></p>
                </div>

                <div class="mb-4 grid grid-cols-[96px_1fr] items-center gap-3">
                    <label for="cycleType" class="text-sm block font-medium"> 繰り返し </label>
                    <select id="cycleType" name="cycleType" class="rounded border p-2 form-input w-min">
                        <option value="">なし</option>
                        <option value="daily">毎日</option>
                        <option value="weekdays">平日</option>
                        <option value="week_start">週始</option>
                        <option value="week_end">週末</option>
                        <option value="weekly">曜日指定</option>
                        <option value="monthly">毎月</option>
                        <option value="yearly">毎年</option>
                    </select>
                </div>

                <!-- 曜日指定の場合のみ表示 -->
                <div id="weeklyOptions">
                    <div class="mb-4 grid grid-cols-[96px_1fr] items-center gap-3">
                        <label class="text-sm block font-medium"></label>
                        <div>
                            <label><input type="checkbox" name="cycleValue" value="0"> 日</label>
                            <label><input type="checkbox" name="cycleValue" value="1"> 月</label>
                            <label><input type="checkbox" name="cycleValue" value="2"> 火</label>
                            <label><input type="checkbox" name="cycleValue" value="3"> 水</label>
                            <label><input type="checkbox" name="cycleValue" value="4"> 木</label>
                            <label><input type="checkbox" name="cycleValue" value="5"> 金</label>
                            <label><input type="checkbox" name="cycleValue" value="6"> 土</label>
                        </div>
                        <p id="cycleValueError" class="col-start-2 text-xs text-red-500 hidden"></p>
                    </div>
                    <div class="mb-4 grid grid-cols-[96px_1fr] items-center gap-3">
                        <label for="holidayCancel" class="text-sm block font-medium"> 祝日を除く </label>

                        <div class="">
                            <input type="checkbox" id="holidayCancel" name="holidayCancel">
                        </div>
                    </div>
                </div>
                <!-- 繰り返しありの場合のみ表示 -->
                <div id="endDateOptions">
                    <div class="mb-4 grid grid-cols-[96px_1fr] items-center gap-3">
                        <label for="endDate" class="text-sm block font-medium"> 繰り返し終了日 </label>

                        <div class="rounded border p-2 form-input w-min">
                            <input type="date" id="endDate" name="endDate">
                        </div>
                        <p id="endDateError" class="col-start-2 text-xs text-red-500 hidden"></p>
                    </div>
                </div>
            </div>
            <%-- 登録ボタン --%>
            <div class="mt-6 flex justify-end gap-2">

                <button type="button" id="taskDeleteButton" class="form-button form-button-delete hidden">削除</button>
                <button type="button" id="taskSaveButton" class="form-button form-button-primary">保存</button>
            </div>

            <%@ include file="_schedule_confirm_dialog.jsp" %>
        </div>
    </div>
</div>

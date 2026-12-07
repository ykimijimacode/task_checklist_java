import { Calendar } from "@fullcalendar/core";
import dayGridPlugin from "@fullcalendar/daygrid";
import timeGridPlugin from "@fullcalendar/timegrid";
import interactionPlugin from "@fullcalendar/interaction";
import jaLocale from "@fullcalendar/core/locales/ja";
import { saveTaskByIntent } from "./task-save";

function formatDateLocal(date) {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, "0");
    const day = String(date.getDate()).padStart(2, "0");

    return `${year}-${month}-${day}`;
}

function formatTimeLocal(date) {
    const hours = String(date.getUTCHours()).padStart(2, "0");
    const minutes = String(date.getUTCMinutes()).padStart(2, "0");

    return `${hours}:${minutes}`;
}

const isEmpty = (val) => val == null || val === "";

document.addEventListener("DOMContentLoaded", () => {

    async function fetchTasks() {
        try {
            const response = await fetch(
                "/api/v1/tasks/calendar_event"
            );

            if (!response.ok) {
                throw new Error(
                    `HTTPエラー: ${response.status}`
                );
            }
            const tasks = await response.json();
            return tasks;
        } catch (error) {
            console.error(
                "タスクの取得に失敗しました:",
                error
            );
            return [];
        }
    }

    async function fetchSchedule(id) {
        try {
            const response = await fetch(
                `/api/v1/schedules/${id}`
            );

            if (!response.ok) {
                throw new Error(
                    `HTTPエラー: ${response.status}`
                );
            }

            const schedules = await response.json();

            return schedules;

        } catch (error) {
            console.error(
                "タスクの取得に失敗しました:",
                error
            );

            return [];
        }
    }

    let holidays = new Set();

    async function loadHolidays() {

        const response = await fetch("/api/v1/holidays");

        if (!response.ok) {
            throw new Error("祝日の取得に失敗しました");
        }

        const data = await response.json();

        holidays = new Set(data.holidays);
    }

    loadHolidays();

    const taskSheet = document.getElementById("taskSheet");
    const taskSheetContent = document.getElementById("taskSheetContent");
    const taskSheetClose = document.getElementById("taskSheetClose");
    const taskSheetOverlay = document.getElementById("taskSheetOverlay");
    const testOpenTaskSheet = document.getElementById("testOpenTaskSheet");

    // フォームを開く
    function openTaskSheet() {
        if (!taskSheet || !taskSheetContent) return;

        taskSheet.classList.remove("hidden");

        requestAnimationFrame(() => {
            taskSheetContent.classList.remove("translate-x-full");
        });
    }

    // フォームを閉じる
    function closeTaskSheet() {
        if (!taskSheet || !taskSheetContent) return;

        taskSheetContent.classList.add("translate-x-full");
        // アニメーション終了後に非表示にする
        setTimeout(() => {
            taskSheet.classList.add("hidden");
        }, 300);
    }

    // 閉じるボタン
    taskSheetClose?.addEventListener("click", closeTaskSheet);

    // 背景クリック
    taskSheetOverlay?.addEventListener("click", closeTaskSheet);

    // 動作確認用ボタン
    testOpenTaskSheet?.addEventListener("click", openTaskSheet);

    // アニメーション終了後に非表示にする
    taskSheetContent?.addEventListener("transitionend", (event) => {
        if (event.propertyName !== "transform") return;

        if (taskSheetContent.classList.contains("translate-x-full")) {
            taskSheet.classList.add("hidden");
        }
    });

    const calendarEl = document.getElementById("calendar");

    if (!calendarEl) return;

    const calendar = new Calendar(calendarEl, {
        plugins: [
            dayGridPlugin,
            timeGridPlugin,
            interactionPlugin
        ],
        events: async function(fetchInfo, successCallback, failureCallback) {
            try {
                const tasks = await fetchTasks();

                successCallback(tasks);
            } catch (error) {
                failureCallback(error);
            }
        },
        dayCellClassNames: dayCellClassNames,
        dayHeaderDidMount: dayHeaderDidMount,
        dateClick: handleDateClick,
        eventClick: handleEventClick,
        locales: [jaLocale],
        locale: "ja",
        timeZone: "Asia/Tokyo",
        initialView: "dayGridMonth",
        headerToolbar: {
            left: "prev,next today",
            center: "title",
            right: "dayGridMonth,timeGridWeek,timeGridDay"
        },
        height: "auto",
        fixedWeekCount: false
    });

    function dayCellClassNames(arg) {
        const date = arg.date;
        const w = date.getDay();
        const dateString = new Intl.DateTimeFormat(
            "sv-SE",
            { timeZone: "Asia/Tokyo" }
        ).format(date);

        const isHoliday = holidays.has(dateString);

        if (w === 0 || isHoliday) return ["fc-holiday"];
        if (w === 6) return ["fc-saturday"];

        return ["fc-weekdays"];
    }

    function dayHeaderDidMount(arg) {

        const headerDate = arg.date;
        const w = headerDate.getDay();
        const dateString = new Intl.DateTimeFormat(
            "sv-SE",
            { timeZone: "Asia/Tokyo" }
        ).format(headerDate);

        const isHoliday = holidays.has(dateString);

        if (isHoliday || w === 0) {
            arg.el.classList.add("fc-holiday");
        } else if (w === 6) {
            arg.el.classList.add("fc-saturday");
        } else {
            arg.el.classList.add("fc-weekdays");
        }
    }

    let initialTask = null;
    let initialSchedule = null;

    function handleDateClick(info) {
        const clickedDate = info.date;

        const task = {
            id: null,
            title: "",
            body: "",
            taskDate: formatDateLocal(clickedDate),
            startTime: formatTimeLocal(clickedDate),
            dueTime: formatTimeLocal(clickedDate),
            allDay: false,
            remindMinutesBefore: "",
            remindEnabled: false,
            remindAt: "",
            completed: false,
            scheduleId: null,
        };

        const schedule = {
            scheduleId: null,
            cycleType: null,
            cycleValue: null,
            startDate: formatDateLocal(clickedDate),
            endDate: null,
            holidayCancel: false,
        };

        fillTaskForm(task);
        fillScheduleForm(schedule, task.taskDate);

        initialTask = null;
        initialSchedule = null;

        openTaskSheet();
    }
    async function handleEventClick(info) {
        const event = info.event;
        const props = event.extendedProps;

        const task = {
            id: event.id,
            title: event.title,
            body: props.body ?? "",
            taskDate: formatDateLocal(event.start),
            startTime: props.taskStartTime ?? "",
            dueTime: props.taskDueTime ?? "",
            allDay: event.allDay,
            remindMinutesBefore: props.remindMinutesBefore ?? "",
            remindEnabled: props.remindEnabled ?? false,
            remindAt: props.remindAt ?? "",
            completed: props.completed ?? false,
            scheduleId: props.scheduleId ?? null
        };

        let schedule;
        if (props.scheduleId != null) {
            schedule = await fetchSchedule(props.scheduleId)
        } else {
            schedule = {
                id: null,
                cycleType: null,
                cycleValue: null,
                startDate: formatDateLocal(event.start),
                endDate: null,
                holidayCancel: false,
            };
        }

        fillTaskForm(task);
        fillScheduleForm(schedule, task.taskDate);

        initialTask = pickTaskEditable(getTaskFormData());
        initialSchedule = props.scheduleId ? normalizeSchedule(getScheduleFormData()) : null;

        openTaskSheet();
    }

    calendar.render();

    function fillTaskForm(task) {
        document.getElementById("id").value =
            task.id ?? "";

        document.getElementById("taskDate").value =
            task.taskDate ?? "";

        document.getElementById("taskTitle").value =
            task.title ?? "";

        document.getElementById("taskBody").value =
            task.body ?? "";

        document.getElementById("taskStartTime").value =
            task.startTime ?? "";

        document.getElementById("taskDueTime").value =
            task.dueTime ?? "";

        document.getElementById("taskAllDay").checked =
            task.allDay ?? false;

        document.getElementById("taskRemindEnabled").checked =
            task.remindEnabled ?? false;

        document.getElementById("taskRemindMinutesBefore").value =
            task.remindMinutesBefore ?? "";

        document.getElementById("taskSheetDescription").textContent =
            task.taskDate + "の予定を" + (task.id ? "更新" : "登録") + "します。";

        document.getElementById("taskSheetTitle").textContent =
            "予定の" + (task.id ? "更新" : "登録");

        document.getElementById("taskDeleteButton").classList.toggle(
            "hidden",
            !task.id
        );

        updateScheduleOptions();
        updateTaskOptions();
        clearAllErrors();
        updateTaskOptions();
    }

    function fillScheduleForm(schedule, taskDate) {
        document.getElementById("scheduleId").value =
            schedule.id ?? "";

        document.getElementById("cycleType").value =
            schedule.cycleType ?? "";

        document.querySelectorAll('input[name="cycleValue"]').forEach((checkbox) => {
            checkbox.checked = (schedule.cycleValue ?? []).includes(checkbox.value);
        });

        document.getElementById("startDate").value =
            schedule.startDate ?? "";

        document.getElementById("endDate").value =
            schedule.endDate ?? "";

        document.getElementById("endDate").min =
            taskDate ?? "";

        document.getElementById("holidayCancel").checked =
            schedule.holidayCancel ?? false;

        document.getElementById("cycleType").dispatchEvent(new Event("change"));

        clearAllErrors();
    }

    function getTaskFormData() {
        return {
            id: document.getElementById("id").value,
            taskDate: document.getElementById("taskDate").value,
            title: document.getElementById("taskTitle").value,
            body: document.getElementById("taskBody").value,
            startTime: document.getElementById("taskStartTime").value,
            dueTime: document.getElementById("taskDueTime").value,
            allDay: document.getElementById("taskAllDay").checked,
            remindEnabled: document.getElementById("taskRemindEnabled").checked,
            remindMinutesBefore: document.getElementById("taskRemindMinutesBefore").value,
        };
    }

    function getScheduleFormData() {
        return {
            id: document.getElementById("scheduleId").value,
            cycleType: document.getElementById("cycleType").value,
            cycleValue: [...document.querySelectorAll('[name="cycleValue"]:checked')].map(el => el.value),
            startDate: document.getElementById("startDate").value,
            endDate: document.getElementById("endDate").value,
            holidayCancel: document.getElementById("holidayCancel").checked,
        };
    }

    const validationFields = {
        title: "titleError",
        startTime: "startTimeError",
        dueTime: "dueTimeError",
        remindMinutesBefore: "remindMinutesBeforeError",
        cycleValue: "cycleValueError",
        endDate: "endDateError",
    };

    // エラーを表示
    function showFieldError(field, message) {
        const errorElement = document.getElementById(
            validationFields[field]
        );

        if (!errorElement) return;

        errorElement.textContent = message;
        errorElement.classList.remove("hidden");
    }

    // エラーを消去
    function clearFieldError(field) {
        const errorElement = document.getElementById(
            validationFields[field]
        );

        if (!errorElement) return;

        errorElement.textContent = "";
        errorElement.classList.add("hidden");
    }

    // 全エラーを消去
    function clearAllErrors() {
        Object.keys(validationFields).forEach(clearFieldError);
    }

    // 入力チェック
    function validateTaskForm(task, schedule) {
        clearAllErrors();

        const errors = {};

        if (!task.title?.trim()) {
            errors.title = "タイトルを入力してください";
        }

        if (!task.allDay && !task.startTime?.trim()) {
            errors.startTime = "開始時刻を入力してください";
        }

        if (!task.allDay && !task.dueTime?.trim()) {
            errors.dueTime = "終了時刻を入力してください";
        }

        if (
            !task.allDay &&
            task.startTime &&
            task.dueTime &&
            task.dueTime < task.startTime
        ) {
            errors.dueTime = "終了時刻は開始時刻以降にしてください";
        }

        if (
            task.remindEnabled &&
            isEmpty(task.remindMinutesBefore)
        ) {
            errors.remindMinutesBefore =
                "時間前リマインドを選択してください";
        }

        if (schedule.cycleType && isEmpty(schedule.endDate)) {
            errors.endDate = "繰り返し終了日を入力してください";
        }

        if (schedule.cycleType && schedule.endDate) {
            if (schedule.endDate < task.taskDate) {
                errors.endDate = "終了日は開始日以降にしてください";
            }
        }
        if (
            schedule.cycleType === "weekly" &&
            schedule.cycleValue.length === 0
        ) {
            errors.cycleValue = "繰り返し曜日を選択してください";
        }

        Object.entries(errors).forEach(([field, message]) => {
            showFieldError(field, message);
        });

        return Object.keys(errors).length === 0;
    }



    function getIntentMap() {
        return {
            "create-single": {
                type: "create-single",
                task: getTaskFormData(),
            },
            "create-schedule": {
                type: "create-schedule",
                task: getTaskFormData(),
                schedule: getScheduleFormData(),
            },
            "update-single": {
                type: "update-single",
                task: getTaskFormData(),
            },
            "update-schedule": {
                type: "update-schedule",
                task: getTaskFormData(),
                schedule: getScheduleFormData(),
            },
            "delete-single": {
                type: "delete-single",
                task: getTaskFormData(),
            },
            "delete-schedule": {
                type: "delete-schedule",
                schedule: getScheduleFormData(),
            },
        };
    }

    const cycleType = document.getElementById("cycleType");
    const weeklyOptions = document.getElementById("weeklyOptions");
    const endDateOptions = document.getElementById("endDateOptions");
    const taskAllDay = document.getElementById("taskAllDay");
    const taskStartTime = document.getElementById("taskStartTime");
    const taskDueTime = document.getElementById("taskDueTime");

    const taskRemindEnabled = document.getElementById("taskRemindEnabled");
    const taskRemindMinutesBefore = document.getElementById("taskRemindMinutesBefore");

    function updateScheduleOptions() {
        const isWeekly = cycleType.value === "weekly";
        const isRepeating = cycleType.value !== "";

        weeklyOptions.hidden = !isWeekly;
        endDateOptions.hidden = !isRepeating;
    }

    function updateTaskOptions() {
        const isAllDay = taskAllDay.checked;
        const isRemindEnabled = taskRemindEnabled.checked;

        taskStartTime.disabled = isAllDay;
        taskDueTime.disabled = isAllDay;

        taskRemindMinutesBefore.disabled = !isRemindEnabled;

        if (isAllDay) {
            taskStartTime.value = "00:00";
            taskDueTime.value = "00:00";
        }

        updateDueTimeMin();
    }

    function updateDueTimeMin() {
        taskDueTime.min = taskAllDay.checked ? "" : taskStartTime.value;
    }

    taskAllDay.addEventListener("change", () => {
        updateTaskOptions();
        clearFieldError("startTime");
        clearFieldError("dueTime");
    });

    taskRemindEnabled.addEventListener("change", () => {
        updateTaskOptions();
        clearFieldError("remindMinutesBefore");
    });

    taskStartTime.addEventListener("change", () => {
        updateDueTimeMin();
        clearFieldError("startTime");
    });

    taskDueTime.addEventListener("change", () => {
        clearFieldError("dueTime");
    });

    cycleType.addEventListener("change", updateScheduleOptions);

    const taskSaveButton = document.getElementById("taskSaveButton");

    taskSaveButton?.addEventListener("click", async () => {

        handleSave();
    });

    const taskDeleteButton = document.getElementById("taskDeleteButton");

    taskDeleteButton?.addEventListener("click", async () => {

        handleDelete();
    });

    function pickTaskEditable(form) {
        return {
            id: form.id,
            title: form.title,
            body: form.body,
            taskDate: form.taskDate,
            startTime: form.startTime,
            dueTime: form.dueTime,
            allDay: form.allDay,
            remindMinutesBefore: form.remindMinutesBefore,
            remindEnabled: form.remindEnabled
        };
    }

    function pickScheduleEditable(form) {
        return {
            id: form.id,
            cycleType: form.cycleType,
            cycleValue: form.cycleValue,
            startDate: form.startDate,
            endDate: form.endDate,
            holidayCancel: form.holidayCancel
        };
    }

    function isEqual(a, b) {
        return JSON.stringify(a) === JSON.stringify(b);
    }

    function normalizeSchedule(form) {
        const editable = pickScheduleEditable(form);

        return {
            ...editable,
            cycleValue: [...(editable.cycleValue ?? [])].sort(
                (a, b) => Number(a) - Number(b)
            )
        };
    }

    function checkFormChanges(
        initialTask,
        initialSchedule,
        taskForm,
        scheduleForm,
        action
    ) {

        const isRecurring = !!document.getElementById("scheduleId").value;

        const isTaskFieldChanged =
            initialTask?.id &&
            !isEqual(
                pickTaskEditable(taskForm),
                pickTaskEditable(initialTask)
            );

        const isScheduleChanged =
            isRecurring &&
            !isEqual(
                normalizeSchedule(scheduleForm),
                normalizeSchedule(initialSchedule)
            );

        const isEditingSchedule =
            Boolean(
                isRecurring &&
                scheduleForm.cycleType !== "" &&
                action === "save" &&
                isScheduleChanged
            );

        const needsConfirm =
            isRecurring &&
            (isTaskFieldChanged || isScheduleChanged);

        return {
            isTaskFieldChanged,
            isScheduleChanged,
            isEditingSchedule,
            needsConfirm
        };
    }

    const confirmDialog =
        document.getElementById("scheduleConfirmDialog");

    const confirmDescription =
        document.getElementById("confirmDescription");

    const updateSingleButton =
        document.getElementById("updateSingleButton");

    const updateScheduleButton =
        document.getElementById("updateScheduleButton");

    const confirmCancelButton =
        document.getElementById("confirmCancelButton");

    let pendingAction = null;

    function openConfirmDialog(isEditingSchedule) {
        if (isEditingSchedule) {
            confirmDescription.textContent =
                "繰り返し設定を変更すると、すべての予定に反映されます。";

            updateSingleButton.hidden = true;
        } else {
            confirmDescription.textContent =
                "この予定だけ変更するか、すべての予定を変更するか選択してください。";

            updateSingleButton.hidden = false;
        }

        confirmDialog.showModal();
    }

    confirmCancelButton.addEventListener("click", () => {
        confirmDialog.close();
        pendingAction = null;
    });

    async function handleSave() {
        const taskForm = getTaskFormData();
        const scheduleForm = getScheduleFormData();

        // 入力チェック
        if (!validateTaskForm(taskForm, scheduleForm)) {
            return;
        }

        const changes = checkFormChanges(
            initialTask,
            initialSchedule,
            taskForm,
            scheduleForm,
            "save"
        );

        if (changes.needsConfirm) {
            pendingAction = {
                action: "save",
                task: taskForm,
                schedule: scheduleForm,
                changes
            };

            openConfirmDialog(changes.isEditingSchedule);
            return;
        }

        pendingAction = {
            action: "save",
            task: taskForm,
            schedule: scheduleForm,
            changes
        };

        await executeAction("save", scheduleForm.cycleType ? "schedule" : "single");
    }
    async function handleDelete() {
        const taskForm = getTaskFormData();
        const scheduleForm = getScheduleFormData();

        const changes = checkFormChanges(
            initialTask,
            initialSchedule,
            taskForm,
            scheduleForm,
            "save"
        );

        if (initialSchedule?.id) {
            pendingAction = {
                action: "delete",
                task: taskForm,
                schedule: scheduleForm,
                changes
            };

            openConfirmDialog(changes.isEditingSchedule);
            return;
        }

        pendingAction = {
            action: "delete",
            task: taskForm,
            schedule: scheduleForm,
            changes
        };

        await executeAction("delete", "single");
    }

    updateSingleButton.addEventListener("click", async () => {
        confirmDialog.close();

        await executeAction(pendingAction.action, "single");
    });

    updateScheduleButton.addEventListener("click", async () => {
        confirmDialog.close();

        await executeAction(pendingAction.action, "schedule");
    });

    async function executeAction(action, scope) {
        if (!pendingAction) {
            return;
        }

        const { task, schedule, changes } = pendingAction;

        let intentType;
        if (action === "save") {
            if (isEmpty(task?.id)) {
                intentType = schedule.cycleType ? "create-schedule" : "create-single";
            } else if (isEmpty(initialSchedule?.id) && !isEmpty(schedule.cycleType)) {
                intentType = "create-schedule";
            } else {
                intentType = scope === "single" ? "update-single" : "update-schedule";
            }
        } else {
            intentType = scope === "single" ? "delete-single" : "delete-schedule";
        }

        const intentMap = getIntentMap();
        const intent = intentMap[intentType];

        const csrfToken = document.querySelector('meta[name="_csrf"]').content;
        const csrfHeader = document.querySelector('meta[name="_csrf_header"]').content;

        const result = await saveTaskByIntent(intent, csrfToken, csrfHeader);

        if (result.ok) {
            pendingAction = null;
            // 保存成功後の画面処理

            calendar.refetchEvents();
            closeTaskSheet();
        } else {
            clearAllErrors();

            const errors = Array.isArray(result.errors)
                ? result.errors
                : [{
                    field: null,
                    defaultMessage:
                        typeof result.errors === "string"
                            ? result.errors
                            : "保存に失敗しました",
                }];

            errors.forEach((error) => {
                if (!error.field) {
                    alert(error.defaultMessage);
                    return;
                }

                const field = error.field.startsWith("task.")
                    ? error.field.substring(5)
                    : error.field;

                if (validationFields[field]) {
                    showFieldError(field, error.defaultMessage);
                } else {
                    console.error(error);
                }
            });
        }
    }

});
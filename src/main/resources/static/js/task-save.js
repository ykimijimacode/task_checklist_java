import {
    createTask,
    updateTask,
    deleteTask,
} from "./api/taskApi";

import {
    createSchedule,
    updateSchedule,
    deleteSchedule,
} from "./api/scheduleApi";

export async function saveTaskByIntent(intent, csrfToken, csrfHeader) {
    switch (intent.type) {

        case "create-single": {
            const res = await createTask(intent.task, csrfToken, csrfHeader);

            if (res.ok) {
                return { ok: true };
            }

            return { ok: false, errors: await getErrorMessage(res) };
        }

        case "create-schedule": {
            const res = await createSchedule(intent.task, intent.schedule, csrfToken, csrfHeader);

            if (res.ok) {
                return { ok: true };
            }

            return { ok: false, errors: await getErrorMessage(res) };
        }

        case "update-single": {
            const res = await updateTask(intent.task, csrfToken, csrfHeader);

            if (res.ok) {
                return { ok: true };
            }

            return { ok: false, errors: await getErrorMessage(res) };
        }

        case "update-schedule": {
            const res = await updateSchedule(intent.task, intent.schedule, csrfToken, csrfHeader);

            if (res.ok) {
                return { ok: true };
            }

            return { ok: false, errors: await getErrorMessage(res) };
        }

        case "delete-single": {
            const res = await deleteTask(intent.task.id, csrfToken, csrfHeader);

            if (res.ok) {
                return { ok: true };
            }

            return { ok: false, errors: await getErrorMessage(res) };
        }

        case "delete-schedule": {
            const res = await deleteSchedule(intent.schedule.id, csrfToken, csrfHeader);

            if (res.ok) {
                return { ok: true };
            }

            return { ok: false, errors: await getErrorMessage(res) };
        }
    }

}

async function getErrorMessage(res) {
    const data = await res.json().catch(() => ({}));
    if (Array.isArray(data.errors)) {
        return data.errors;
    }

    return [
        {
            field: null,
            defaultMessage:
                data.message ?? data.error ?? "保存に失敗しました",
        },
    ];
}


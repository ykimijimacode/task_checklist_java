export const createSchedule = (task, payload, csrfToken, csrfHeader) =>
    fetch("/api/v1/schedules", {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            [csrfHeader]: csrfToken
        },
        body: JSON.stringify({
            schedule: payload,
            task: task
        }),
    });

export const updateSchedule = (task, payload, csrfToken, csrfHeader) =>
    fetch(`/api/v1/schedules/${payload.id}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json",
            [csrfHeader]: csrfToken
        },
        body: JSON.stringify({
            schedule: payload,
            task: task
        }),
    });

export const deleteSchedule = (id, csrfToken, csrfHeader) =>
    fetch(`/api/v1/schedules/${id}`, {
        method: "DELETE",
        headers: {
            [csrfHeader]: csrfToken
        },
    });
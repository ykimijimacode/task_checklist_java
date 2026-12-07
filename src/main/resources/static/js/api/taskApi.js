export const createTask = async (payload, csrfToken, csrfHeader) =>
    await fetch("/api/v1/tasks", {
        method: "POST",
		headers: {
		    "Content-Type": "application/json",
		    [csrfHeader]: csrfToken
		},
		body: JSON.stringify({ task: payload }),
    });

export const updateTask = async (payload, csrfToken, csrfHeader) =>
    await fetch(`/api/v1/tasks/${payload.id}`, {
        method: "PUT",
		headers: {
		    "Content-Type": "application/json",
		    [csrfHeader]: csrfToken
		},
		body: JSON.stringify({ task: payload }),
    });

export const deleteTask = async (id, csrfToken, csrfHeader) =>
    await fetch(`/api/v1/tasks/${id}`, {
		headers: {
		    "Content-Type": "application/json",
		    [csrfHeader]: csrfToken
		},
        method: "DELETE",
    });
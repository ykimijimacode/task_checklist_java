
const contextPath = document.currentScript.dataset.contextPath;

let currentTaskId = null;
let taskMemos = [];
let activeMemoPosition = 1;

const MAX_MEMOS = 4;

// -------------------------
// 初期化・イベント登録
// -------------------------

document.addEventListener("DOMContentLoaded", () => {
    // 検索ボタン
    document.getElementById("searchButton").addEventListener("click", () => {
        document.getElementById("searchForm").submit();
    });

    // ダイアログを閉じる
    document.getElementById("closeButton").addEventListener("click", () => {
        closeTaskDetail();
    });

    // 完了状態の切り替え
    document.querySelectorAll(
        ".task-complete-icon, .task-complete-switch"
    ).forEach(button => {
        button.addEventListener("click", event => {
            event.stopPropagation();
            toggleTaskCompleted(button.dataset.taskId);
        });
    });

    // メモ保存ボタン
    document.getElementById("memoSaveButton").addEventListener("click", async () => {
        await saveMemos();
    });

    // メモ入力
    document.getElementById("memoBody").addEventListener("input", saveMemoBody);

    // ファイル添付
    document.getElementById("attachFileInput").addEventListener("change", async event => {
        await attachFileUpload(event);
    });
});

// -------------------------
// API共通処理
// -------------------------

async function taskApiFetch(url, options = {}) {
    const headers = {
        ...options.headers
    };

    const method = (options.method ?? "GET").toUpperCase();

    // GET以外はCSRFトークンを付与
    if (method !== "GET") {
        const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
        const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;

        if (csrfToken && csrfHeader) {
            headers[csrfHeader] = csrfToken;
        }
    }

    const requestOptions = {
        ...options,
        method,
        headers
    };

    // FormDataの場合はContent-Typeをブラウザに設定させる
    if (options.body instanceof FormData) {
        delete headers["Content-Type"];
    } else if (
        options.body &&
        typeof options.body === "object"
    ) {
        headers["Content-Type"] = "application/json";
        requestOptions.body = JSON.stringify(options.body);
    }

    return fetch(contextPath + url, requestOptions);
}

// -------------------------
// タスク詳細
// -------------------------

async function openTaskDetail(taskId) {
    currentTaskId = taskId;

    const modal = document.getElementById("taskDetailModal");
    const overlay = document.getElementById("taskDetailOverlay");

    modal.classList.remove("hidden");
    overlay.classList.remove("hidden");

    // 読み込み中の表示
    document.getElementById("detailTitle").textContent = "読み込み中";
    document.getElementById("detailDate").textContent = "";
    document.getElementById("detailTime").textContent = "";
    document.getElementById("detailBody").textContent = "";
    document.getElementById("memoTabs").replaceChildren();
    document.getElementById("memoBody").value = "";
    document.getElementById("attachList").replaceChildren();

    try {
        // タスク詳細を取得
        const response = await taskApiFetch(`/api/v1/tasks/${taskId}`);

        if (!response.ok) {
            throw new Error("タスク詳細の取得に失敗しました");
        }

        const task = await response.json();

        // 読み込み中に別タスクへ切り替わった場合は無視
        if (currentTaskId != taskId) {
            return;
        }

        document.getElementById("detailTitle").textContent = task.title ?? "";
        document.getElementById("detailDate").textContent = task.taskDate ?? "";

        document.getElementById("detailTime").textContent = task.detailTime;

        document.getElementById("detailBody").textContent = task.body ?? "";

        // メモ・添付ファイルを取得
        await Promise.all([
            loadMemos(taskId),
            loadAttaches(taskId)
        ]);
    } catch (error) {
        console.error(error);

        if (currentTaskId == taskId) {
            alert("タスク詳細を取得できませんでした");
        }
    }
}

// タスク詳細モーダルを閉じる
function closeTaskDetail() {
    currentTaskId = null;

    const modal = document.getElementById("taskDetailModal");
    const overlay = document.getElementById("taskDetailOverlay");

    modal.classList.add("hidden");
    overlay.classList.add("hidden");
}

// -------------------------
// メモ
// -------------------------

// メモ一覧を取得
async function loadMemos(taskId) {
    const response = await taskApiFetch(`/api/v1/tasks/${taskId}/memo`);

    if (!response.ok) {
        throw new Error("メモの取得に失敗しました");
    }

    taskMemos = await response.json();
    activeMemoPosition = 1;

    renderMemos();
}

// メモのタブと入力欄を描画
function renderMemos() {
    const tabs = document.getElementById("memoTabs");
    const textarea = document.getElementById("memoBody");

    tabs.replaceChildren();

    // メモタブ
    taskMemos.forEach(memo => {
        const button = document.createElement("button");

        button.type = "button";
        button.textContent = String(memo.position);
        button.className =
            "px-3 py-1 text-sm border-b-2 " +
            (activeMemoPosition === memo.position
                ? "border-slate-800 font-semibold"
                : "border-transparent text-slate-400");

        button.addEventListener("click", () => {
            activeMemoPosition = memo.position;
            renderMemos();
        });

        tabs.appendChild(button);
    });

    // メモ追加ボタン
    if (taskMemos.length < MAX_MEMOS) {
        const addButton = document.createElement("button");

        addButton.type = "button";
        addButton.textContent = "+";
        addButton.className =
            "px-2 py-1 text-sm text-slate-500 hover:text-slate-800";

        addButton.addEventListener("click", () => {
            const position = taskMemos.length + 1;

            taskMemos.push({
                position,
                body: ""
            });

            activeMemoPosition = position;
            renderMemos();
        });

        tabs.appendChild(addButton);

        // メモがない場合は最初のメモを自動追加
        if (taskMemos.length === 0) {
            addButton.click();
        }
    }

    const activeMemo = taskMemos.find(
        memo => memo.position === activeMemoPosition
    );

    textarea.value = activeMemo?.body ?? "";
}

// 入力内容を配列に反映
function saveMemoBody(event) {
    const memo = taskMemos.find(
        memo => memo.position === activeMemoPosition
    );

    if (memo) {
        memo.body = event.target.value;
    } else {
        taskMemos.push({
            position: activeMemoPosition,
            body: event.target.value
        });
    }
}

// メモを保存
async function saveMemos() {
    if (currentTaskId == null) {
        return;
    }

    try {
        const response = await taskApiFetch(
            `/api/v1/tasks/${currentTaskId}/memos`,
            {
                method: "PUT",
                body: {
                    memos: taskMemos
                }
            }
        );

        if (!response.ok) {
            throw new Error("メモの保存に失敗しました");
        }

        alert("メモを保存しました");
    } catch (error) {
        console.error(error);
        alert("メモを保存できませんでした");
    }
}

// -------------------------
// 添付ファイル
// -------------------------

// 添付ファイル一覧を取得
async function loadAttaches(taskId) {
    const response = await taskApiFetch(
        `/api/v1/tasks/${taskId}/attaches`
    );

    if (!response.ok) {
        throw new Error("添付ファイルの取得に失敗しました");
    }

    const files = await response.json();

    renderAttaches(taskId, files);
}

// 添付ファイル一覧を描画
function renderAttaches(taskId, files) {
    const list = document.getElementById("attachList");

    list.replaceChildren();

    files.forEach(file => {
        const li = document.createElement("li");
        li.className = "flex justify-between items-center";

        const left = document.createElement("div");
        left.className = "flex items-center gap-2";

        // 削除ボタン
        const removeButton = document.createElement("button");

        removeButton.type = "button";
        removeButton.appendChild(createTrashIcon());
        removeButton.className = "p-2 text-red-500 hover:text-red-700";
        removeButton.title = "削除";

        removeButton.addEventListener("click", () => {
            removeAttach(taskId, file.id);
        });

        // ファイル名
        const fileName = document.createElement("span");

        fileName.className = "text-sm";
        fileName.textContent = file.fileName;

        left.append(removeButton, fileName);

        // ダウンロードリンク
        const downloadLink = document.createElement("a");

        downloadLink.href =
            `${contextPath}/api/v1/tasks/${taskId}/attaches/${file.id}/download`;
        downloadLink.target = "_blank";
        downloadLink.rel = "noopener noreferrer";
        downloadLink.textContent = "⬇";
        downloadLink.className = "text-blue-600";

        li.append(left, downloadLink);
        list.appendChild(li);
    });
}

// 削除アイコンを作成
function createTrashIcon() {
    const icon = document.createElement("img");

    icon.src = `${contextPath}/images/trash.svg`;

    return icon;
}

// 添付ファイルアップロード
async function attachFileUpload(event) {
    if (!currentTaskId) {
        return;
    }

    const file = event.target.files[0];

    if (!file) {
        return;
    }

    const formData = new FormData();

    formData.append("file", file);

    try {
        const response = await taskApiFetch(
            `/api/v1/tasks/${currentTaskId}/attaches`,
            {
                method: "POST",
                body: formData
            }
        );

        if (!response.ok) {
            const data = await response.json().catch(() => ({}));

            throw new Error(
                data.errors?.join("\n") ?? "アップロードに失敗しました"
            );
        }

        // アップロード後に一覧を再取得
        await loadAttaches(currentTaskId);
    } catch (error) {
        console.error(error);
        alert(error.message);
    } finally {
        // 同じファイルを再度選べるようにする
        event.target.value = "";
    }
}

// 添付ファイル削除
async function removeAttach(taskId, attachId) {
    const ok = window.confirm("この添付ファイルを削除しますか？");

    if (!ok) {
        return;
    }

    try {
        const response = await taskApiFetch(
            `/api/v1/tasks/${taskId}/attaches/${attachId}`,
            {
                method: "DELETE"
            }
        );

        if (!response.ok) {
            throw new Error("添付ファイルの削除に失敗しました");
        }

        await loadAttaches(taskId);
    } catch (error) {
        console.error(error);
        alert("添付ファイルを削除できませんでした");
    }
}

// -------------------------
// タスク完了状態
// -------------------------

// 完了状態を更新
async function updateCompleted(taskId, completed) {
    const response = await taskApiFetch(
        `/api/v1/tasks/${taskId}/complete`,
        {
            method: "PUT",
            body: {
                completed
            }
        }
    );

    if (!response.ok) {
        throw new Error("完了状態の更新に失敗しました");
    }
}

// 完了状態を切り替え
async function toggleTaskCompleted(taskId) {
    const switchButton = document.querySelector(
        `.task-complete-switch[data-task-id="${taskId}"]`
    );

    const completed = switchButton.dataset.state !== "checked";

    // 見た目を先に更新
    updateCompleteAppearance(taskId, completed);

    try {
        // DB更新
        await updateCompleted(taskId, completed);
    } catch (error) {
        // 失敗したら元の状態に戻す
        updateCompleteAppearance(taskId, !completed);

        console.error(error);
        alert("完了状態の更新に失敗しました");
    }
}

// 完了状態に応じて表示を更新
function updateCompleteAppearance(taskId, completed) {
    // アイコン
    const iconButton = document.querySelector(
        `.task-complete-icon[data-task-id="${taskId}"]`
    );

    const icon = iconButton.querySelector("img");

    icon.src =
        `${contextPath}/images/${completed ? "check.svg" : "cross.svg"}`;

    // スイッチ
    const switchButton = document.querySelector(
        `.task-complete-switch[data-task-id="${taskId}"]`
    );

    switchButton.dataset.state = completed ? "checked" : "unchecked";
    switchButton.setAttribute("aria-checked", String(completed));
    switchButton.classList.toggle("bg-slate-900", completed);
    switchButton.classList.toggle("bg-input", !completed);

    // 丸の位置
    const thumb = switchButton.querySelector(".task-complete-thumb");

    thumb.classList.toggle("translate-x-0", completed);
    thumb.classList.toggle("translate-x-[-16px]", !completed);
}

// -------------------------
// JSPから呼び出す関数
// -------------------------

window.openTaskDetail = openTaskDetail;

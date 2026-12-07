document.addEventListener("DOMContentLoaded", () => {
    const searchForm = document.getElementById("searchForm");
    const searchButton = document.getElementById("searchButton");

    const detailModal = document.getElementById("remindHistoryDetailModal");
    const detailOverlay = document.getElementById("detailOverlay");
    const detailClose = document.getElementById("remindHistoryDetailClose");

    // 現在表示しているリマインド履歴ID
    let currentId = null;

    // コンテキストパス
    const contextPath = searchForm.dataset.contextPath;

    // 検索ボタン
    searchButton.addEventListener("click", () => {
        searchForm.submit();
    });

    // 閉じるボタン
    detailClose.addEventListener("click", closeDetail);

    // モーダルの外側をクリックした場合も閉じる
    detailOverlay.addEventListener("click", (event) => {
        if (event.target !== detailClose) {
            closeDetail();
        }
    });

    // API呼び出し共通処理
    async function apiFetch(url, options = {}) {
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

        // FormDataの場合はContent-Typeを自動設定させる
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

    // リマインド履歴詳細モーダルを開く
    async function openDetail(id) {
        currentId = id;

        detailModal.classList.remove("hidden");
        detailOverlay.classList.remove("hidden");

        // 読み込み中の表示
        document.getElementById("detailSubject").textContent = "読み込み中";
        document.getElementById("detailSentAt").textContent = "";
        document.getElementById("detailBody").textContent = "";

        try {
            // 詳細取得
            const response = await apiFetch(`/api/v1/remind_histories/${id}`);

            if (!response.ok) {
                throw new Error("リマインド履歴詳細の取得に失敗しました");
            }

            const remindHistory = await response.json();

            // モーダルを開いている間に別の履歴へ切り替わった場合は無視
            if (currentId !== id) return;

            document.getElementById("detailSubject").textContent = remindHistory.subject ?? "";
            document.getElementById("detailSentAt").textContent = remindHistory.sentAt ?? "";
            document.getElementById("detailBody").textContent = remindHistory.body ?? "";

        } catch (error) {
            console.error(error);
            alert("リマインド履歴詳細を取得できませんでした");
        }
    }

    // リマインド履歴詳細モーダルを閉じる
    function closeDetail() {
        currentId = null;

        detailModal.classList.add("hidden");
        detailOverlay.classList.add("hidden");
    }

    // HTMLから呼び出せるようにする
    window.openDetail = openDetail;
});
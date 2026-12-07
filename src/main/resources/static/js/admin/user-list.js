document.addEventListener("DOMContentLoaded", () => {
    // 検索ボタン
    document.getElementById("searchButton").addEventListener("click", () => {
        document.getElementById("searchForm").submit();
    });

    // 新規作成ボタン
    document.getElementById("newButton").addEventListener("click", () => {
        location.href = document.getElementById("newButton").dataset.url;
    });
});
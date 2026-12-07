document.addEventListener("DOMContentLoaded", () => {
	const modal = document.getElementById("deleteModal");

	if (!modal) return;
	const closeButton = document.getElementById("deleteModalClose");
    const userIdInput = document.getElementById("deleteUserId");
	const xButton = document.getElementById("deleteModalX");

    document.querySelectorAll(".deleteModalOpen").forEach(button => {
        button.addEventListener("click", event => {
            event.stopPropagation();

            userIdInput.value = button.dataset.userId;

            modal.showModal();
        });
    });

		closeButton.addEventListener("click", () => {
		    modal.close();
		});
		// 右上の×ボタン
		xButton.addEventListener("click", () => {
		    modal.close();
		});

		// モーダル外（背景）をクリックしたとき
		modal.addEventListener("click", (event) => {
		    if (event.target === modal) {
		        modal.close();
		    }
		});
});
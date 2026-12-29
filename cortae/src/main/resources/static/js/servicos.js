document.addEventListener("DOMContentLoaded", () => {
    const modal = document.getElementById("modal-novo-servico");

    if (!modal) {
        return;
    }

    document.querySelectorAll("[data-abrir-modal]").forEach((botao) => {
        botao.addEventListener("click", () => modal.showModal());
    });

    modal.querySelectorAll("[data-fechar-modal]").forEach((botao) => {
        botao.addEventListener("click", () => modal.close());
    });

    modal.addEventListener("click", (evento) => {
        if (evento.target === modal) {
            modal.close();
        }
    });

    if (modal.dataset.aberto === "true") {
        modal.showModal();
    }
});
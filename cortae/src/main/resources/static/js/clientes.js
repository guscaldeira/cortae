document.addEventListener("DOMContentLoaded", () => {
    const modal = document.getElementById("modal-novo-cliente");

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

    const telefone = document.getElementById("telefone");

    if (telefone) {
        telefone.addEventListener("input", () => {
            const d = telefone.value.replace(/\D/g, "").slice(0, 11);
            let t = d;
            if (d.length > 10) {
                t = "(" + d.slice(0, 2) + ") " + d.slice(2, 7) + "-" + d.slice(7);
            } else if (d.length > 6) {
                t = "(" + d.slice(0, 2) + ") " + d.slice(2, 6) + "-" + d.slice(6);
            } else if (d.length > 2) {
                t = "(" + d.slice(0, 2) + ") " + d.slice(2);
            } else if (d.length > 0) {
                t = "(" + d;
            }
            telefone.value = t;
        });
    }
});
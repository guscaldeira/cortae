document.addEventListener("DOMContentLoaded", () => {
    const cep = document.getElementById("cep");
    const telefone = document.getElementById("telefone");
    const estado = document.getElementById("estado");

    if (cep) {
        cep.addEventListener("input", () => {
            const d = cep.value.replace(/\D/g, "").slice(0, 8);
            cep.value = d.length > 5 ? d.slice(0, 5) + "-" + d.slice(5) : d;
        });
    }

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

    if (estado) {
        estado.addEventListener("input", () => {
            estado.value = estado.value.replace(/[^a-zA-Z]/g, "").toUpperCase().slice(0, 2);
        });
    }
});
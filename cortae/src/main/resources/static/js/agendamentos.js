document.addEventListener('DOMContentLoaded', () => {
    const filtro = document.getElementById('filtro-barbeiro');
    if (filtro) {
        filtro.addEventListener('change', () => filtro.form.submit());
    }
});
document.querySelectorAll('[data-alternar-dia]').forEach((caixa) => {
    caixa.addEventListener('change', () => {
        const linha = caixa.closest('tr');
        linha.querySelectorAll('input[type="time"]').forEach((campo) => {
            campo.disabled = !caixa.checked;
        });
    });
});
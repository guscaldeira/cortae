document.addEventListener('DOMContentLoaded', () => {
    const filtro = document.getElementById('filtro-barbeiro');
    if (filtro) {
        filtro.addEventListener('change', () => filtro.form.submit());
    }

    document.querySelectorAll('.agenda__concluir').forEach(formulario => {
        formulario.addEventListener('submit', evento => {
            if (!window.confirm(formulario.dataset.confirmar)) {
                evento.preventDefault();
            }
        });
    });
    
    const modal = document.getElementById('modal-novo-agendamento');
    if (!modal) {
        return;
    }

    document.querySelectorAll('[data-abrir-modal]').forEach(botao => {
        botao.addEventListener('click', () => modal.showModal());
    });

    modal.querySelectorAll('[data-fechar-modal]').forEach(botao => {
        botao.addEventListener('click', () => modal.close());
    });

    modal.addEventListener('click', evento => {
        if (evento.target === modal) {
            modal.close();
        }
    });

    if (modal.dataset.aberto === 'true') {
        modal.showModal();
    }
});
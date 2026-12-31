document.addEventListener('DOMContentLoaded', function () {
    var modal = document.getElementById('suporte-modal');
    var cartao = modal.querySelector('.suporte-modal__cartao');
    var botaoFechar = modal.querySelector('[data-fechar]');
    var titulo = document.getElementById('suporte-modal-titulo');
    var corpo = document.getElementById('suporte-modal-corpo');
    var busca = document.getElementById('busca-suporte');
    var itens = document.querySelectorAll('.suporte__item');
    var vazio = document.getElementById('faq-vazio');
    var ultimoGatilho = null;

    function normalizar(texto) {
        return texto.toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '');
    }

    function abrir(gatilho) {
        var conteudo = document.getElementById(gatilho.dataset.alvo);
        if (!conteudo) {
            return;
        }
        titulo.textContent = conteudo.dataset.titulo;
        corpo.replaceChildren.apply(corpo, Array.from(conteudo.cloneNode(true).childNodes));
        ultimoGatilho = gatilho;
        modal.classList.add('suporte-modal--aberto');
        document.body.classList.add('suporte-modal-aberto');
        cartao.focus();
    }

    function fechar() {
        modal.classList.remove('suporte-modal--aberto');
        document.body.classList.remove('suporte-modal-aberto');
        if (ultimoGatilho) {
            ultimoGatilho.focus();
        }
    }

    document.querySelectorAll('[data-alvo]').forEach(function (botao) {
        botao.addEventListener('click', function () {
            abrir(botao);
        });
    });

    modal.addEventListener('click', function (evento) {
        if (evento.target === modal || evento.target.closest('[data-fechar]')) {
            fechar();
        }
    });

    document.addEventListener('keydown', function (evento) {
        if (!modal.classList.contains('suporte-modal--aberto')) {
            return;
        }
        if (evento.key === 'Escape') {
            fechar();
        } else if (evento.key === 'Tab') {
            evento.preventDefault();
            botaoFechar.focus();
        }
    });

    busca.addEventListener('input', function () {
        var termo = normalizar(busca.value.trim());
        var visiveis = 0;
        itens.forEach(function (item) {
            var botao = item.querySelector('[data-alvo]');
            var conteudo = document.getElementById(botao.dataset.alvo);
            var texto = normalizar(botao.textContent + ' ' + conteudo.textContent);
            var corresponde = texto.includes(termo);
            item.hidden = !corresponde;
            if (corresponde) {
                visiveis++;
            }
        });
        vazio.textContent = visiveis > 0 ? '' : 'Nenhuma pergunta encontrada.';
    });
});
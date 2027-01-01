document.addEventListener('DOMContentLoaded', () => {
    const canvas = document.getElementById('grafico-faturamento');
    if (!canvas || !window.analiseGrafico || typeof Chart === 'undefined') {
        return;
    }

    const dados = window.analiseGrafico;
    const moeda = valor => 'R$ ' + Number(valor).toLocaleString('pt-BR', { minimumFractionDigits: 2, maximumFractionDigits: 2 });

    new Chart(canvas, {
        type: 'line',
        data: {
            labels: dados.rotulos,
            datasets: [
                {
                    label: 'Atual',
                    data: dados.atual,
                    borderColor: '#a47716',
                    backgroundColor: 'rgba(164, 119, 22, 0.15)',
                    fill: true,
                    tension: 0.3,
                    borderWidth: 3,
                    pointRadius: 3
                },
                {
                    label: 'Anterior',
                    data: dados.anterior,
                    borderColor: '#6f6657',
                    borderDash: [6, 6],
                    tension: 0.3,
                    borderWidth: 2,
                    pointRadius: 0
                }
            ]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            interaction: { mode: 'index', intersect: false },
            plugins: {
                legend: { position: 'top', align: 'end', labels: { color: '#d3c4b1', usePointStyle: true } },
                tooltip: { callbacks: { label: contexto => contexto.dataset.label + ': ' + moeda(contexto.parsed.y) } }
            },
            scales: {
                x: { ticks: { color: '#d3c4b1' }, grid: { display: false } },
                y: {
                    beginAtZero: true,
                    ticks: { color: '#d3c4b1', callback: valor => 'R$ ' + valor.toLocaleString('pt-BR') },
                    grid: { color: 'rgba(211, 196, 177, 0.1)' }
                }
            }
        }
    });
});
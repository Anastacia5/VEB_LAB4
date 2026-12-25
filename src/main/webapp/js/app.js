const canvas = document.getElementById('area-canvas');
const ctx = canvas.getContext('2d');
const form = document.getElementById('point-form');
const xInput = document.getElementById('x');
const yInput = document.getElementById('y');
const rInput = document.getElementById('r');
const formError = document.getElementById('form-error');
const graphError = document.getElementById('graph-error');
const resultMessage = document.getElementById('result-message');
const historyBody = document.getElementById('history-body');
const savedPoints = document.querySelectorAll('.saved-point');

const CENTER = canvas.width / 2;
const SCALE = 42;
const points = [];
savedPoints.forEach((element) => points.push({
    x: Number(element.dataset.x), y: Number(element.dataset.y),
    r: Number(element.dataset.r), hit: element.dataset.hit === 'true'
}));

function px(x) {
    return CENTER + x * SCALE;
}
function py(y) {
    return CENTER - y * SCALE;
}

function drawAxes() {
    ctx.clearRect(0, 0, canvas.width, canvas.height);
    ctx.fillStyle = '#fff';
    ctx.fillRect(0, 0, canvas.width, canvas.height);

    // сетка и подписи координат
    ctx.strokeStyle = '#eee8f1';
    ctx.lineWidth = 1;
    for (let value = -5; value <= 5; value++) {
        ctx.beginPath(); ctx.moveTo(px(value), 18); ctx.lineTo(px(value), canvas.height - 18); ctx.stroke();
        ctx.beginPath(); ctx.moveTo(18, py(value)); ctx.lineTo(canvas.width - 18, py(value)); ctx.stroke();
        if (value !== 0) {
            ctx.fillStyle = '#716b75'; ctx.font = '11px Arial';
            ctx.textAlign = 'center'; ctx.fillText(String(value), px(value), CENTER + 17);
            ctx.textAlign = 'right'; ctx.fillText(String(value), CENTER - 8, py(value) + 4);
        }
    }

    // оси и стрелки
    ctx.strokeStyle = '#29252d'; ctx.fillStyle = '#29252d'; ctx.lineWidth = 1.8;
    ctx.beginPath(); ctx.moveTo(18, CENTER); ctx.lineTo(canvas.width - 18, CENTER); ctx.stroke();
    ctx.beginPath(); ctx.moveTo(CENTER, canvas.height - 18); ctx.lineTo(CENTER, 18); ctx.stroke();
    ctx.beginPath(); ctx.moveTo(canvas.width - 18, CENTER); ctx.lineTo(canvas.width - 27, CENTER - 5); ctx.lineTo(canvas.width - 27, CENTER + 5); ctx.fill();
    ctx.beginPath(); ctx.moveTo(CENTER, 18); ctx.lineTo(CENTER - 5, 27); ctx.lineTo(CENTER + 5, 27); ctx.fill();
    ctx.font = 'bold 14px Arial'; ctx.textAlign = 'left'; ctx.fillText('X', canvas.width - 14, CENTER - 10); ctx.fillText('Y', CENTER + 10, 17);
    ctx.textAlign = 'left'; ctx.fillText('0', CENTER + 7, CENTER + 15);
}

function drawArea(r) {
    if (!Number.isFinite(r) || r <= 0) return;
    ctx.fillStyle = 'rgba(141, 54, 189, 0.48)';
    ctx.strokeStyle = '#8432b3'; ctx.lineWidth = 2;

    // четверть круга
    ctx.beginPath();
    ctx.moveTo(px(0), py(0));
    ctx.arc(px(0), py(0), r * SCALE, -Math.PI / 2, 0, false);
    ctx.closePath(); ctx.fill(); ctx.stroke();

    // треугольник
    ctx.beginPath();
    ctx.moveTo(px(-r / 2), py(0));
    ctx.lineTo(px(0), py(0)); ctx.lineTo(px(0), py(r / 2));
    ctx.closePath(); ctx.fill(); ctx.stroke();

    // прямоугольник
    ctx.beginPath();
    ctx.rect(px(0), py(0), r * SCALE, r * SCALE);
    ctx.fill();
    ctx.stroke();
}

function redraw() {
    drawAxes();
    drawArea(Number(rInput.value));
    points.forEach((point) => {
        ctx.beginPath(); ctx.arc(px(point.x), py(point.y), 5, 0, Math.PI * 2);
        ctx.fillStyle = point.hit ? '#23834b' : '#c43d4d'; ctx.fill();
        ctx.strokeStyle = '#fff'; ctx.lineWidth = 1.5; ctx.stroke();
    });
}

function parseY() {
    // Возвращаем строку, а не number
    const normalized = yInput.value.trim().replace(',', '.');
    if (!/^[+-]?(?:\d+(?:\.\d*)?|\.\d+)$/.test(normalized)) return null;
    const value = Number(normalized);
    return Number.isFinite(value) && value >= -5 && value <= 5 ? normalized : null;
}

function validateForm() {
    formError.textContent = '';
    if (!xInput.value) { formError.textContent = 'Выберите координату X.'; return false; }
    if (parseY() === null) { formError.textContent = 'Введите число Y от -5 до 5.'; return false; }
    if (!rInput.value) { formError.textContent = 'Выберите радиус R.'; return false; }
    return true;
}

async function sendPoint(x, y, r, fromGraph = false) {
    const params = new URLSearchParams({ x: String(x), y: String(y), r: String(r), graph: String(fromGraph) });
    const response = await fetch(`${window.location.pathname.replace(/\/app$/, '')}/points?${params.toString()}`, {
        method: 'GET', headers: { 'Accept': 'application/json' }
    });
    const responseText = await response.text();
    let data;
    try {
        data = JSON.parse(responseText);
    } catch (parseError) {
        console.error('Сервер вернул не JSON:', response.status, responseText);
        throw new Error(
            response.status
                ? `Сервер вернул ошибку ${response.status}. Проверьте консоль WildFly.`
                : 'Не удалось получить корректный ответ от сервера.'
        );
    }

    if (!response.ok) throw new Error(data.error || 'Не удалось проверить точку.');

    points.unshift({ x: Number(data.x), y: Number(data.y), r: Number(data.r), hit: data.hit });
    addHistoryRow(data);
    resultMessage.textContent = `Точка (${data.x}; ${data.y}) при R = ${data.r}: ${data.hit ? 'попадание' : 'промах'}.`;
    resultMessage.className = `result-message ${data.hit ? 'success' : 'failure'}`;
    redraw();
}

function addHistoryRow(data) {
    const empty = historyBody.querySelector('.empty-row');
    if (empty) empty.remove();
    const row = document.createElement('tr');
    [data.x, data.y, data.r].forEach((value) => {
        const cell = document.createElement('td'); cell.textContent = value; row.appendChild(cell);
    });
    const resultCell = document.createElement('td');
    const badge = document.createElement('span'); badge.className = `status ${data.hit ? 'hit' : 'miss'}`;
    badge.textContent = data.hit ? 'Попадание' : 'Промах'; resultCell.appendChild(badge); row.appendChild(resultCell);
    const timeCell = document.createElement('td'); timeCell.textContent = data.time; row.appendChild(timeCell);
    historyBody.prepend(row);
}

form.addEventListener('submit', async (event) => {
    event.preventDefault();
    if (!validateForm()) return;
    try {
        await sendPoint(xInput.value, parseY(), rInput.value);
        formError.textContent = '';
    } catch (error) { formError.textContent = error.message; }
});

rInput.addEventListener('change', redraw);
canvas.addEventListener('click', async (event) => {
    graphError.textContent = '';
    if (!rInput.value) {
        graphError.textContent = 'Невозможно определить координаты: сначала выберите радиус R.';
        return;
    }
    const rect = canvas.getBoundingClientRect();
    const canvasX = (event.clientX - rect.left) * (canvas.width / rect.width);
    const canvasY = (event.clientY - rect.top) * (canvas.height / rect.height);
    const x = Number(((canvasX - CENTER) / SCALE).toFixed(4));
    const y = Number(((CENTER - canvasY) / SCALE).toFixed(4));
    try { await sendPoint(x, y, rInput.value, true); }
    catch (error) { graphError.textContent = error.message; }
});

redraw();

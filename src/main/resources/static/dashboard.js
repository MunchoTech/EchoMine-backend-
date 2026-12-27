const connectionStatus = document.querySelector('#connection-status');
const lastSync = document.querySelector('#last-sync');
const sensorCount = document.querySelector('#sensor-count');
const readingCount = document.querySelector('#reading-count');
const latestReading = document.querySelector('#latest-reading');
const refreshButton = document.querySelector('#refresh-button');
const readingRows = document.querySelector('#reading-rows');
const tableState = document.querySelector('#table-state');
const resultsCount = document.querySelector('#results-count');
const sensorFilter = document.querySelector('#sensor-filter');
const temperatureChart = document.querySelector('#temperature-chart');
const chartDescription = document.querySelector('#chart-description');
const chartState = document.querySelector('#chart-state');
let allReadings = [];

const dateTimeFormat = new Intl.DateTimeFormat(undefined, {
    dateStyle: 'medium',
    timeStyle: 'short',
});

async function getJson(path) {
    const response = await fetch(path, {
        headers: { Accept: 'application/json' },
        cache: 'no-store',
    });
    const body = await response.json().catch(() => ({}));
    if (!response.ok) {
        throw new Error(body.message || `Request failed with status ${response.status}`);
    }
    return body;
}

function setConnection(message, state) {
    connectionStatus.classList.toggle('is-online', state === 'online');
    connectionStatus.classList.toggle('is-error', state === 'error');
    connectionStatus.lastChild.textContent = ` ${message}`;
}

function formatDate(value) {
    if (!value) return 'No readings yet';
    const date = new Date(value);
    return Number.isNaN(date.getTime()) ? 'Unknown time' : dateTimeFormat.format(date);
}

async function refreshSummary() {
    refreshButton.disabled = true;
    try {
        const summary = await getJson('/api/sensor-data/summary');
        sensorCount.textContent = summary.sensorCount.toLocaleString();
        readingCount.textContent = summary.totalReadings.toLocaleString();
        latestReading.textContent = formatDate(summary.lastReadingAt);
        lastSync.textContent = dateTimeFormat.format(new Date());
        setConnection('API connected', 'online');
    } catch (error) {
        setConnection('API unavailable', 'error');
        latestReading.textContent = 'Unable to load';
        console.error('Could not refresh the EchoMine summary:', error);
    } finally {
        refreshButton.disabled = false;
    }
}

function addCell(row, text, className = '') {
    const cell = document.createElement('td');
    cell.textContent = text;
    if (className) cell.className = className;
    row.append(cell);
}

function renderReadings(readings) {
    allReadings = readings;
    renderTemperatureChart(readings);
    applyReadingFilter();
}

function renderTemperatureChart(readings) {
    const points = readings
        .filter((reading) => Number.isFinite(Number(reading.temperature)) && reading.timestamp)
        .slice()
        .sort((left, right) => new Date(left.timestamp) - new Date(right.timestamp));

    temperatureChart.querySelectorAll('.chart-generated').forEach((node) => node.remove());
    if (points.length === 0) {
        temperatureChart.hidden = true;
        chartState.textContent = 'Temperature trends will appear when sensors send readings.';
        chartState.hidden = false;
        chartDescription.textContent = 'No temperature readings are available.';
        return;
    }

    temperatureChart.hidden = false;
    chartState.hidden = true;
    const height = 220;
    const left = 48;
    const right = 780;
    const top = 18;
    const bottom = 178;
    const values = points.map((point) => Number(point.temperature));
    const rawMin = Math.min(...values);
    const rawMax = Math.max(...values);
    const padding = Math.max((rawMax - rawMin) * 0.16, 1);
    const min = rawMin - padding;
    const max = rawMax + padding;
    const x = (index) => points.length === 1 ? (left + right) / 2 : left + (index / (points.length - 1)) * (right - left);
    const y = (value) => bottom - ((value - min) / (max - min)) * (bottom - top);
    const svgNamespace = 'http://www.w3.org/2000/svg';
    const makeSvg = (name, attributes = {}) => {
        const node = document.createElementNS(svgNamespace, name);
        Object.entries(attributes).forEach(([key, value]) => node.setAttribute(key, value));
        node.classList.add('chart-generated');
        return node;
    };

    for (let step = 0; step < 3; step += 1) {
        const value = max - (step / 2) * (max - min);
        const yPosition = y(value);
        temperatureChart.append(makeSvg('line', { x1: left, y1: yPosition, x2: right, y2: yPosition, class: 'chart-grid-line' }));
        const label = makeSvg('text', { x: left - 10, y: yPosition + 3, 'text-anchor': 'end', class: 'chart-axis-label' });
        label.textContent = value.toFixed(1);
        temperatureChart.append(label);
    }

    const path = points.map((point, index) => `${index === 0 ? 'M' : 'L'} ${x(index)} ${y(Number(point.temperature))}`).join(' ');
    temperatureChart.append(makeSvg('path', { d: path, class: 'chart-line' }));
    points.forEach((point, index) => {
        temperatureChart.append(makeSvg('circle', {
            cx: x(index), cy: y(Number(point.temperature)), r: 3.5,
            class: 'chart-point',
        }));
    });
    const firstLabel = makeSvg('text', { x: left, y: height - 8, class: 'chart-axis-label' });
    firstLabel.textContent = dateTimeFormat.format(new Date(points[0].timestamp));
    const lastLabel = makeSvg('text', { x: right, y: height - 8, 'text-anchor': 'end', class: 'chart-axis-label' });
    lastLabel.textContent = dateTimeFormat.format(new Date(points.at(-1).timestamp));
    temperatureChart.append(firstLabel, lastLabel);
    chartDescription.textContent = `Temperature ranges from ${rawMin.toFixed(1)} to ${rawMax.toFixed(1)} degrees Celsius across ${points.length} recent readings.`;
}

function applyReadingFilter() {
    const query = sensorFilter.value.trim().toLocaleLowerCase();
    const readings = allReadings.filter((reading) =>
        (reading.sensorId || '').toLocaleLowerCase().includes(query));
    readingRows.replaceChildren();
    resultsCount.textContent = query
        ? `${readings.length} of ${allReadings.length} readings`
        : `${readings.length} ${readings.length === 1 ? 'reading' : 'readings'}`;
    if (readings.length === 0) {
        tableState.textContent = allReadings.length === 0
            ? 'No sensor readings have arrived yet.'
            : `No sensors match “${sensorFilter.value.trim()}”.`;
        tableState.hidden = false;
        return;
    }

    tableState.hidden = true;
    readings.forEach((reading) => {
        const row = document.createElement('tr');
        addCell(row, reading.sensorId || 'Unknown sensor', 'sensor-id');
        addCell(row, `${Number(reading.temperature).toFixed(1)} °C`);
        addCell(row, `${Number(reading.gasLevel).toFixed(1)} ppm`);
        addCell(row, Number(reading.vibration).toFixed(2));
        addCell(row, `${Number(reading.pressure).toLocaleString()} Pa`);
        addCell(row, formatDate(reading.timestamp), 'reading-time');
        readingRows.append(row);
    });
}

async function refreshReadings() {
    try {
        renderReadings(await getJson('/api/sensor-data?limit=50'));
    } catch (error) {
        allReadings = [];
        readingRows.replaceChildren();
        resultsCount.textContent = 'Feed unavailable';
        tableState.textContent = 'Could not load readings. Check the API connection and try again.';
        tableState.hidden = false;
        console.error('Could not refresh sensor readings:', error);
    }
}

sensorFilter.addEventListener('input', applyReadingFilter);

let dashboardRefreshInProgress = false;

async function refreshDashboard() {
    if (dashboardRefreshInProgress) return;
    dashboardRefreshInProgress = true;
    try {
        await Promise.all([refreshSummary(), refreshReadings()]);
    } finally {
        dashboardRefreshInProgress = false;
    }
}

refreshButton.addEventListener('click', refreshDashboard);
refreshDashboard();
window.setInterval(refreshDashboard, 30_000);

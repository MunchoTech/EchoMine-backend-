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
    applyReadingFilter();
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

refreshButton.addEventListener('click', refreshSummary);
sensorFilter.addEventListener('input', applyReadingFilter);
refreshSummary();
refreshReadings();

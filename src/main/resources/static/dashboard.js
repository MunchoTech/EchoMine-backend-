const connectionStatus = document.querySelector('#connection-status');
const lastSync = document.querySelector('#last-sync');
const sensorCount = document.querySelector('#sensor-count');
const readingCount = document.querySelector('#reading-count');
const latestReading = document.querySelector('#latest-reading');
const refreshButton = document.querySelector('#refresh-button');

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

refreshButton.addEventListener('click', refreshSummary);
refreshSummary();

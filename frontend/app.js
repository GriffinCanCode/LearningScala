const API_BASE = 'http://localhost:8080/api';

async function scrapeSingle() {
    const url = document.getElementById('url').value.trim();
    const selector = document.getElementById('selector').value.trim();
    const output = document.getElementById('output');

    if (!url || !selector) {
        output.innerHTML = '<span class="error">Please enter both URL and selector</span>';
        return;
    }

    output.innerHTML = '<span class="loading">Scraping...</span>';

    try {
        const response = await fetch(`${API_BASE}/scrape`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ url, selector })
        });

        const data = await response.json();
        
        if (data.success) {
            output.innerHTML = `<span class="success">✓ Success!</span>\n\n${formatResults(data)}`;
        } else {
            output.innerHTML = `<span class="error">✗ Failed</span>\n\n${JSON.stringify(data, null, 2)}`;
        }
    } catch (error) {
        output.innerHTML = `<span class="error">Error: ${error.message}</span>`;
    }
}

async function scrapeBatch() {
    const urlsText = document.getElementById('urls').value.trim();
    const selector = document.getElementById('batch-selector').value.trim();
    const output = document.getElementById('output');

    if (!urlsText || !selector) {
        output.innerHTML = '<span class="error">Please enter URLs and selector</span>';
        return;
    }

    const urls = urlsText.split('\n').map(u => u.trim()).filter(u => u);
    
    output.innerHTML = '<span class="loading">Batch scraping...</span>';

    try {
        const response = await fetch(`${API_BASE}/batch`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ urls, selector })
        });

        const data = await response.json();
        output.innerHTML = `<span class="success">✓ Batch Complete!</span>\n\n${formatBatchResults(data)}`;
    } catch (error) {
        output.innerHTML = `<span class="error">Error: ${error.message}</span>`;
    }
}

function formatResults(data) {
    return `Timestamp: ${new Date(data.timestamp).toLocaleString()}
Found ${data.data.length} items:
${data.data.map((item, i) => `  ${i + 1}. ${item}`).join('\n')}`;
}

function formatBatchResults(data) {
    return data.results.map((result, i) => {
        return `Result ${i + 1}:
  Success: ${result.success}
  Items: ${result.data.length}
  ${result.data.slice(0, 5).map(item => `  - ${item}`).join('\n')}
  ${result.data.length > 5 ? `  ... and ${result.data.length - 5} more` : ''}`;
    }).join('\n\n');
}


document.addEventListener('DOMContentLoaded', () => {

    // --- Tab Navigation Logic ---
    const navTabs = document.querySelectorAll('.nav-tab');
    const tabPanes = document.querySelectorAll('.tab-pane');

    navTabs.forEach(tab => {
        tab.addEventListener('click', () => {
            // Remove active class from all
            navTabs.forEach(t => t.classList.remove('active'));
            tabPanes.forEach(p => p.classList.remove('active', 'hidden'));
            tabPanes.forEach(p => p.style.display = 'none');

            // Add active to clicked tab
            tab.classList.add('active');
            const targetId = tab.getAttribute('data-target');
            const targetPane = document.getElementById(targetId);
            targetPane.style.display = 'block';
            targetPane.classList.add('active');

            // If history tab clicked, fetch data
            if (targetId === 'historySection') {
                fetchHistory();
            }
        });
    });

    // --- Single Email Scan ---
    const form = document.getElementById('verifyForm');
    const emailInput = document.getElementById('emailInput');
    const useClaudeToggle = document.getElementById('useClaudeToggle');
    const verifyBtn = document.getElementById('verifyBtn');
    
    const resultSection = document.getElementById('resultSection');
    const riskBadge = document.getElementById('riskBadge');
    // ... [existing UI elements for single result] ...
    
    if(form) {
        form.addEventListener('submit', async (e) => {
            e.preventDefault();
            const email = emailInput.value.trim();
            if (!email) return;

            toggleBtnLoading(verifyBtn, true);
            resultSection.classList.add('hidden');
            document.getElementById('claudeAnalysisSection').classList.add('hidden');

            try {
                const response = await fetch('http://localhost:8080/api/validateEmail', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ email: email, useClaude: useClaudeToggle.checked })
                });

                if (!response.ok) throw new Error('Server returned an error');
                const data = await response.json();
                displaySingleResults(data);
            } catch (error) {
                alert('Failed to verify email.');
                console.error(error);
            } finally {
                toggleBtnLoading(verifyBtn, false);
            }
        });
    }

    function displaySingleResults(data) {
        document.getElementById('resEmail').textContent = data.email;
        const resFormat = document.getElementById('resFormat');
        resFormat.textContent = data.formatStatus;
        resFormat.className = `value ${data.formatStatus}`;
        
        const resDomain = document.getElementById('resDomain');
        resDomain.textContent = data.domainStatus;
        resDomain.className = `value ${data.domainStatus}`;
        
        document.getElementById('resReason').textContent = data.reason;

        riskBadge.textContent = `${data.riskLevel} Risk`;
        riskBadge.className = `badge ${data.riskLevel.toLowerCase()}`;

        if (data.claudeAnalysis) {
            document.getElementById('resClaude').textContent = data.claudeAnalysis;
            document.getElementById('claudeAnalysisSection').classList.remove('hidden');
        }
        resultSection.classList.remove('hidden');
    }

    // --- Bulk Upload logic ---
    const bulkForm = document.getElementById('bulkForm');
    const bulkFileInput = document.getElementById('bulkFileInput');
    const bulkBtn = document.getElementById('bulkBtn');
    const bulkResultSection = document.getElementById('bulkResultSection');
    const bulkTableBody = document.getElementById('bulkTableBody');

    if(bulkForm) {
        bulkForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const file = bulkFileInput.files[0];
            if (!file) return;

            toggleBtnLoading(bulkBtn, true);
            bulkResultSection.classList.add('hidden');
            bulkTableBody.innerHTML = ''; 

            const formData = new FormData();
            formData.append('file', file);
            formData.append('useClaude', false); // Optional: keep false for bulk to save API hits

            try {
                const response = await fetch('http://localhost:8080/api/bulkValidate', {
                    method: 'POST',
                    body: formData
                });
                
                if(!response.ok) throw new Error("Bulk API Error");
                const results = await response.json();
                
                results.forEach(res => {
                    const tr = document.createElement('tr');
                    tr.innerHTML = `
                        <td>${res.email}</td>
                        <td><span class="badge-td ${res.riskLevel.toLowerCase()}">${res.riskLevel}</span></td>
                        <td>${res.reason}</td>
                    `;
                    bulkTableBody.appendChild(tr);
                });
                
                bulkResultSection.classList.remove('hidden');
            } catch (err) {
                alert("Error parsing file.");
            } finally {
                toggleBtnLoading(bulkBtn, false);
            }
        });
    }

    // --- History Fetching Logic ---
    const historyTableBody = document.getElementById('historyTableBody');
    async function fetchHistory() {
        historyTableBody.innerHTML = `<tr><td colspan="5" class="text-center loader-cell"><div class="loader inline-loader"></div></td></tr>`;
        try {
            const response = await fetch('http://localhost:8080/api/history');
            const data = await response.json();
            
            historyTableBody.innerHTML = '';
            if(data.length === 0) {
                historyTableBody.innerHTML = `<tr><td colspan="5" class="text-center">No history found.</td></tr>`;
                return;
            }

            data.reverse().forEach(row => {
                const tr = document.createElement('tr');
                const dateChunk = new Date(row.createdAt).toLocaleString();
                tr.innerHTML = `
                    <td>${row.id}</td>
                    <td>${row.email}</td>
                    <td><span class="badge-td ${row.riskLevel.toLowerCase()}">${row.riskLevel}</span></td>
                    <td>${row.reason}</td>
                    <td>${dateChunk}</td>
                `;
                historyTableBody.appendChild(tr);
            });
        } catch(e) {
            historyTableBody.innerHTML = `<tr><td colspan="5" class="text-center">Failed to load history.</td></tr>`;
        }
    }

    function toggleBtnLoading(btnElement, isLoading) {
        const text = btnElement.querySelector('.btn-text');
        const loader = btnElement.querySelector('.loader');
        if(isLoading) {
            text.classList.add('hidden');
            loader.classList.remove('hidden');
            btnElement.disabled = true;
        } else {
            text.classList.remove('hidden');
            loader.classList.add('hidden');
            btnElement.disabled = false;
        }
    }
});

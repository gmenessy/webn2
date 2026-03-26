document.addEventListener('DOMContentLoaded', () => {
    // Load agent profiles initially
    loadAgents();

    const form = document.getElementById('case-form');
    form.addEventListener('submit', async (e) => {
        e.preventDefault();

        // Show loading state
        document.getElementById('submit-btn').classList.add('hidden');
        document.getElementById('loading').classList.remove('hidden');

        try {
            // 1. Create Case
            const formData = new FormData();
            formData.append('title', document.getElementById('title').value);
            formData.append('description', document.getElementById('description').value);
            formData.append('question', document.getElementById('question').value);

            const fileInput = document.getElementById('file');
            if(fileInput.files.length > 0) {
                formData.append('file', fileInput.files[0]);
            }

            const createRes = await fetch('/api/cases', {
                method: 'POST',
                body: formData
            });

            if (!createRes.ok) throw new Error('Fehler beim Anlegen des Falls.');
            const createdCase = await createRes.json();

            // 2. Run Simulation
            const rounds = document.getElementById('rounds').value;
            const simRes = await fetch(`/api/cases/${createdCase.id}/simulate?rounds=${rounds}`, {
                method: 'POST'
            });

            if (!simRes.ok) throw new Error('Fehler bei der Simulation.');
            const simulatedCase = await simRes.json();

            // 3. Display Results
            displayResults(simulatedCase);

        } catch (error) {
            alert('Ein Fehler ist aufgetreten: ' + error.message);
            document.getElementById('submit-btn').classList.remove('hidden');
            document.getElementById('loading').classList.add('hidden');
        }
    });
});

async function loadAgents() {
    try {
        const res = await fetch('/api/cases/agents');
        const agents = await res.json();
        const container = document.getElementById('agents-container');

        agents.forEach(agent => {
            const isTenth = agent.tenthMan;
            const card = document.createElement('div');
            card.className = `agent-card ${isTenth ? 'agent-tenth' : ''}`;
            card.innerHTML = `
                <h4>${agent.name}</h4>
                <p><strong>Rolle:</strong> ${agent.role}</p>
                <p><strong>Fokus:</strong> ${agent.focus}</p>
                <p><strong>Stil:</strong> ${agent.style}</p>
                <p><strong>Besonderheit:</strong> ${isTenth ? 'Achter Mann (Advocatus Diaboli)' : 'Konsens-Team'}</p>
            `;
            container.appendChild(card);
        });
    } catch (error) {
        console.error("Fehler beim Laden der Agenten:", error);
    }
}

function displayResults(data) {
    // Hide step 1, show step 2
    document.getElementById('step-1').classList.add('hidden');
    document.getElementById('step-2').classList.remove('hidden');

    document.getElementById('res-title').innerText = data.title;

    // --- Synthese Tab ---
    const res = data.finalResult || {};
    document.getElementById('syn-text').innerText = res.synthesis || 'Keine Synthese verfügbar.';

    populateList('syn-pros', res.pros);
    populateList('syn-cons', res.cons);
    populateList('syn-risks', res.risks);
    populateList('syn-recs', res.recommendations);

    // --- Runden Tab ---
    const roundsContainer = document.getElementById('rounds-container');
    roundsContainer.innerHTML = '';

    data.rounds.forEach(round => {
        const card = document.createElement('div');
        card.className = 'round-card';

        let agentsHtml = '';
        round.agentResponses.forEach(ar => {
            agentsHtml += `
                <div class="agent-resp">
                    <strong>${ar.agentName}:</strong> ${ar.content}
                </div>`;
        });

        card.innerHTML = `
            <h3>Runde ${round.roundNumber}</h3>
            <div class="box">
                <h4>Agenten Meinungen:</h4>
                <div style="max-height: 250px; overflow-y: auto; background: #fff; padding: 10px; border: 1px solid #eee;">
                    ${agentsHtml}
                </div>
            </div>
            <div class="consensus-box">
                <h4>🧠 Konsens (Aggregation):</h4>
                <p>${round.consensus}</p>
            </div>
            <div class="tenth-man-box">
                <h4>🔥 Kritik vom 8. Mann (${round.tenthManCritique.agentName}):</h4>
                <p>${round.tenthManCritique.content}</p>
            </div>
        `;
        roundsContainer.appendChild(card);
    });
}

function populateList(elementId, items) {
    const el = document.getElementById(elementId);
    el.innerHTML = '';
    if (items && items.length > 0) {
        items.forEach(item => {
            const li = document.createElement('li');
            li.innerText = item;
            el.appendChild(li);
        });
    } else {
        el.innerHTML = '<li>Keine Daten.</li>';
    }
}

// Tab Navigation Logic
function showTab(tabId) {
    // Buttons
    document.querySelectorAll('.tab-btn').forEach(btn => btn.classList.remove('active'));
    event.currentTarget.classList.add('active');

    // Content
    document.querySelectorAll('.tab-content').forEach(content => {
        if(content.id === tabId) {
            content.classList.remove('hidden');
            content.classList.add('active');
        } else {
            content.classList.remove('active');
            content.classList.add('hidden');
        }
    });
}

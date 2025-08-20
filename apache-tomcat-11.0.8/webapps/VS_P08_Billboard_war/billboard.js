console.log("billboard.js mit WebSocket geladen");

let socket;
let billboardData = [];
let originalContent = {};

function $(id) {
    return document.getElementById(id);
}

function connectWebSocket() {
    socket = new WebSocket("ws://" + "192.168.178.139:8080" + "/VS_P08_Billboard_war/BillBoardSocket");

    socket.onopen = () => {
        console.log("WebSocket verbunden");
        // Keine "init"-Nachricht nötig, Server sendet initialen Zustand automatisch
    };

    socket.onmessage = (event) => {
        const response = JSON.parse(event.data);
        updateBillboardData(response.u, response.d);
        renderJsonData();
        updateOriginalContent();
        $('timestamp').innerHTML = new Date().toString();
    };

    socket.onclose = () => {
        console.log("WebSocket Verbindung geschlossen");
        setTimeout(connectWebSocket, 3000);
    };

    socket.onerror = (err) => {
        console.error("WebSocket Fehler:", err);
    };
}

function sendMessageToServer(message) {
    if (socket.readyState === WebSocket.OPEN) {
        socket.send(JSON.stringify(message));
    } else {
        console.warn("WebSocket nicht verbunden");
    }
}

function updateBillboardData(updated, deleted) {
    updated?.forEach(item => {
        billboardData[item.id] = {
            id: item.id,
            content: item.t,
            timestamp: item.ts,
            editable: item.e
        };
    });
    deleted?.forEach(id => {
        billboardData[id] = {
            id: id,
            content: "<empty>",
            timestamp: 0,
            editable: false
        };
    });
}

function renderJsonData() {
    let html = '<table border="1" cellspacing="0" cellpadding="4">';
    html += '<tr><th>ID</th><th>Text</th><th>Aktion</th></tr>';

    for (let i = 0; i < 10; i++) {
        const item = billboardData[i] || { id: i, content: "<empty>", editable: true };
        let inputStyle, inputProps, buttons, rowStyle = '';

        if (item.content === "<empty>") {
            inputStyle = 'background-color:#eee; color:#888;';
            inputProps = 'readonly';
            buttons = `<button disabled style="color:#aaa;">Speichern</button>
                       <button disabled style="color:#aaa;">Löschen</button>`;
            rowStyle = ' style="background-color:#eee;"';
        } else if (item.editable) {
            inputStyle = 'background-color:#e0f7fa; color:#d32f2f; font-weight:bold;';
            inputProps = '';
            buttons = `<button onclick="putWebSocket(${item.id})">Speichern</button>
                       <button onclick="deleteWebSocket(${item.id})">Löschen</button>`;
        } else {
            inputStyle = 'background-color:#e0f7fa; color:#c83c95; font-weight:bold;';
            inputProps = 'readonly';
            buttons = `<button disabled style="color:#aaa;">Speichern</button>
                       <button disabled style="color:#aaa;">Löschen</button>`;
            rowStyle = ' style="background-color:#eee;"';
        }

        html += `
            <tr${rowStyle}>
                <td>${item.id}</td>
                <td>
                    <input 
                        type="text" 
                        id="input_field_${item.id}" 
                        value="${item.content}" ${inputProps} 
                        style="${inputStyle}" 
                    />
                </td>
                <td>${buttons}</td>
            </tr>
        `;
    }

    html += '</table>';
    $('posters').innerHTML = html;
}

function updateOriginalContent() {
    Object.keys(originalContent).forEach(k => delete originalContent[k]);
    for (let i = 0; i <= 9; i++) {
        const input = $(`input_field_${i}`);
        if (input) {
            originalContent[`input_field_${i}`] = input.value;
        }
    }
}

function sendUpdate() {
    const content = $("contents").value.trim();
    if (!content) return;
    sendMessageToServer({
        action: "create",
        payload: { content }
    });
    $("contents").value = "";
}

function putWebSocket(id) {
    const index = `input_field_${id}`;
    const currContent = originalContent[index];
    const newContent = $(index).value;

    if (currContent === newContent) return;
    sendMessageToServer({
        action: "update",
        payload: { id, content: newContent }
    });
}

function deleteWebSocket(id) {
    sendMessageToServer({
        action: "delete",
        payload: { id }
    });
}

// Initialisierung starten
window.onload = () => {
    connectWebSocket();
};

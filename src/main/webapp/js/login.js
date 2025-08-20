console.log("login.js geladen mit IP: " + IP);

let socket;

function connectWebSocket() {
    socket = new WebSocket("ws://" + IP + ":" + PORT + "/VS_Hausarbeit_war/LoginSocket");

    socket.onopen = () => {
        console.log("Verbunden mit " + socket.url);
    };

    socket.onclose = () => {
        console.log("WebSocket Verbindung geschlossen");
        setTimeout(connectWebSocket, 3000);
    };

    socket.onerror = (error) => {
        console.error("WebSocket Fehler:", error);
    };

    socket.addEventListener("error", (error) => {
        console.error("WebSocket Fehler", error);
    });

    socket.addEventListener("message", (event) => {
        const data = JSON.parse(event.data);
        logResponse(data);

        if (data.success === true) {
            localStorage.setItem("SessionToken", data.token);
            localStorage.setItem("Username", data.name)
            console.log("Versucht zur lobbylist.html weiter zu leiten");
            window.location.href = "lobbylist.html";
        } else {
            alert("Fehler: " + data.message);
        }
    });
}

window.onload = () => {
    connectWebSocket();
};

function sendCredentials(type) {
    const username = document.getElementById("username").value.trim();
    const password = document.getElementById("password").value;

    if (!username || !password) {
        alert("Bitte Benutzername und Passwort eingeben." + username + password);
        return;
    }

    const request = {
        type: type, // login or register
        username: username,
        password: password
    };

    logRequest(request);
    if (socket && socket.readyState === WebSocket.OPEN) {
        socket.send(JSON.stringify(request));
    } else {
        console.warn("WebSocket noch nicht bereit – versuche in 500ms erneut zu senden...");
        setTimeout(() => {
            if (socket && socket.readyState === WebSocket.OPEN) {
                socket.send(JSON.stringify(request));
            } else {
                alert("Verbindung zum Server nicht verfügbar. Bitte erneut versuchen.");
            }
        }, 500);
    }
}

document.addEventListener("DOMContentLoaded", () => {
   document.getElementById("loginBtn").addEventListener("click", () =>sendCredentials("login"));
   document.getElementById("registerBtn").addEventListener("click", () =>sendCredentials("register"));
});

function logRequest(request) {
    console.log("[OUT] " + request);
}

function logResponse(response) {
    console.log("[IN] " + response);
}
console.log("login.js geladen mit IP: " + IP);

(function () {
    let socket;
    socket = new WebSocket("ws://" + IP + ":8080" + "/VS_Hausarbeit_war/LobbylistSocket");
    socket.onopen = () => {
        const token = localStorage.getItem("SessionToken");
        const name = localStorage.getItem("Username");
        if (!token) {
            alert("Token ungültig");
            window.location.href = BASE_URL;
            return;
        }
        if (!name) {
            alert("Name ungültig");
            window.location.href = BASE_URL;
            return;
        }
        const request = JSON.stringify({
                type: "auth_request",
                token: token,
                name: name
            });
        logRequest(request);
        socket.send(request);
    };

    socket.onmessage = (event) => {
        const data = JSON.parse(event.data);
        logResponse(data);
        switch (data.type) {
            case "auth_response":
                if (!data.success) {
                    alert("Token und Name stimmen nicht überein");
                    localStorage.removeItem("SessionToken");
                    localStorage.removeItem("Username")
                    window.location.href = BASE_URL;
                } else {
                    console.log("Erfolgreich authentifiziert.");
                }
                break;

            case "lobbylist":
                renderLobbies(data.lobbies);
                break;

            case "lobby_added":
                addLobby(data.lobby);
                break;

            case "lobby_removed":
                removeLobby(data.lobbyId);
                break;

            case "lobby_created":
                if (data.token && data.lobbyId) {
                    console.log("Weiterleitung zu", BASE_URL + `/gameRoom.html?room=${encodeURIComponent(data.lobbyId)}`);
                    window.location.href = BASE_URL + `/gameRoom.html?room=${encodeURIComponent(data.lobbyId)}`;
                }
                break;
            case "joined_lobby":
                if (data.success) {
                    console.log("Weiterleitung zu", BASE_URL + `/gameRoom.html?room=${encodeURIComponent(data.lobbyId)}`);
                    window.location.href = BASE_URL + `/gameRoom.html?room=${encodeURIComponent(data.lobbyId)}`;
                }
                break;
            case "error":
                alert("Fehler vom Server: " + data.message);
                break;

            default:
                console.warn("Unbekannter Nachrichtentyp:", data.type);
        }
    };

    socket.onerror = (error) => {
        console.error("WebSocket Fehler", error);
        alert("Verbindungsfehler. Bitte später erneut versuchen.");
    };

    socket.onclose = () => {
        console.warn("WebSocket geschlossen");
        //window.location.href = `${window.location.origin}/VS_Hausarbeit_war/index.html`;
    };

    document.getElementById("logoutBtn").addEventListener("click", () => {
        const request = JSON.stringify({ type: "logout"});
        logRequest(request);
        socket.send(request);
        localStorage.removeItem("SessionToken");
        localStorage.removeItem("Username")
        console.log("Logout");
        window.location.href = BASE_URL;
    });

    document.getElementById("createRoomBtn").addEventListener("click", () => {
        document.getElementById("roomNameInput").value = "";
        document.getElementById("createRoomDialog").showModal();
    });

    document.getElementById("cancelDialogBtn").addEventListener("click", () => {
        document.getElementById("createRoomDialog").close();
    });

    document.getElementById("createRoomDialog").addEventListener("close", () => {
        const name = document.getElementById("roomNameInput").value.trim();
        if (name !== "") {
            const request = JSON.stringify({
                type: "create_lobby",
                name: name
            })
            logRequest(request);
            socket.send(request);
        }
    });

    const lobbyMap = new Map();

    function renderLobbies(lobbies) {
        lobbyMap.clear();
        lobbies.forEach(lobby => {
            lobbyMap.set(lobby.id, lobby);
        });
        updateLobbyList();
    }

    function addLobby(lobby) {
        lobbyMap.set(lobby.id, lobby);
        updateLobbyList();
    }

    function removeLobby(lobbyId) {
        lobbyMap.delete(lobbyId);
        updateLobbyList();
    }

    function updateLobbyList() {
        const list = document.getElementById("roomList");
        list.innerHTML = "";
        lobbyMap.forEach(lobby => {
            const li = document.createElement("li");
            li.textContent = lobby.name;

            const joinBtn = document.createElement("button");
            joinBtn.textContent = "Beitreten";
            joinBtn.addEventListener("click", () => {
                const request = JSON.stringify({
                    type: "join_lobby",
                    lobbyId: lobby.id
                });
                logRequest(request);
                socket.send(request);
            });

            li.appendChild(joinBtn);
            list.appendChild(li);
        });
    }

    function logRequest(request) {
        console.log("[OUT] " + request);
    }

    function logResponse(response) {
        console.log("[IN] " + response);
    }
})();
/**
 * Klasse ist der Manager für den WebSocket Datenverkehr. Es leitet/verarbeitet
 * die Server Websocket Anfragen und ruft basierend auf den JSON Daten entsprechende Funktionen auf
 * author: Louis Pelster
 */
console.log("login.js geladen mit IP: " + IP);

//Default Werte (werden vom Server angepasst)
let nameGameRoom = "GAMEROOM NAME";
let numParticipants = 0;
let numRounds = 0;
let timePerDrawing = 0;
//
let isDrawingEnabled = false;
let drawing = false;

// Zeichen Elemente Default Status
let pencilActive = true;
let eraserActive = false;

//(WebSocket verbinden!Name nicht wie Projekt sondern gelaunched URL (.._war))
const roomId = new URLSearchParams(window.location.search).get("room");
const socket = new WebSocket("ws://" + IP + `:8080/VS_Hausarbeit_war/socketGameRoom/${roomId}`);

socket.onopen = () => {
    console.log("Socket verbunden...");

    const token = localStorage.getItem("SessionToken");
    const name = localStorage.getItem("Username");

    if (!token) {
        alert("Token ungültig");
        window.location.href = `${window.location.origin}/index.html`;
        return;
    }

    const request = JSON.stringify({
        type: "auth_request",
        token: token,
        name: name
    })
    logRequest(request);
    socket.send(request);
};

socket.onclose = () => {
    console.log("Socket geschlossen.");
}
/**
 * Funktion: socket.onmessage()
 * Beschreibung: Methode nimmt eingehende JSON Daten an und verarbeitet mit einem
 * switch case nur die erforderlichen JSON Elemente. Dies wird basierend auf dem JSON "type" entschieden.
 * Der Inhalt vom JSON Daten Type Paket wird vom Server festgelegt.
 * author: Louis Pelster
 */
socket.onmessage = (event) => {
    const data = JSON.parse(event.data);

    switch (data.type) {
        case "auth_response":
            if (!data.success) {
                alert("Token ungültig");
                sessionStorage.removeItem("SessionToken");
                window.location.href = `${window.location.origin}/index.html`;
            } else {
                console.log("Erfolgreich authentifiziert.");
            }
            break;
        case "GMSETTINGS":
            nameGameRoom = data.name;
            numParticipants = data.numParticipants;
            numRounds = data.numRounds;
            timePerDrawing = data.timer;

            updateRoundInfo(0, numRounds);
            updatePlayerName(data.playername) //data.playername
            break;
        case "GAMESTATUS":
            updateGameStatus(data.status, data.playerName, data.playerScore);
            break;
        case "NEWROUND":
            updateRoundInfo(data.roundNumber, numRounds);
            break;
        case "TOGGLE":
            isDrawingEnabled = data.enabled;
            clearCanvas();
            break;
        case "BEGIN":
            beginPath(data.x, data.y);
            break;
        case "DRAW":
            pencilActive = true;
            eraserActive = false;
            beginDraw(data.x, data.y);
            break;
        case "ERASE":
            eraserActive = true;
            pencilActive = false;
            beginDraw(data.x, data.y);
            break;
        case "USERS":
            updatePlayerList(data.players);
            break;
        case "CHOOSEWORD":
            if(isDrawingEnabled){
                showWordSelection(data);
            }
            break;
        case "STARTTIMER":
            activateWordGuessField();
            startTimerRound();
            break;
        case "WORDCORRECT":
            handleCorrectWordGuess(data.word);
        case "WORDHEADLINE":
            updateGameStatus("zeichne " + data.word);
            break;
        default:
            break;
    }
};
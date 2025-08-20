/**
 * Klasse updatet bei Server Anfragen die jeweilige(n) View Element(e).
 * AUßerdem wird auf Anfrage eine Wortauswahl angezeigt. Eine Timer Uhr wird ebenfalls implementiert
 * author: Louis Pelster
 */
const statusElement = document.getElementById("gameStatus");
const roundDiv = document.getElementById("roundInfo");
const playerList = document.getElementById("playerList");
const overlay = document.getElementById("wordSelectionOverlay");
const container = document.getElementById("wordButtonsContainer");
const header = document.getElementById("wordSelectionHeader");
const playerName = document.getElementById("playerName");

const inputField = document.getElementById("guessWordInput");

function updatePlayerList(players) {
    playerList.innerHTML = "";
    players.forEach((player) => {
        const li = document.createElement("li");
        li.textContent = `${player.name} (${player.score})`;
        playerList.appendChild(li);
    });
}

function updatePlayerName(name) {
    playerName.textContent = "Spieler: " + name;
    //document.getElementById("playerName").textContent = "Spieler: " + name;
}

function updateGameStatus(gamestatus, playername, pscore) {
    if (statusElement) { //wenn geladen true
        if(gamestatus === "FINISHED"){
            statusElement.textContent = playername + " hat mit " + pscore + "Punkten gewonnen!"
        }else{
            if(playername != null){
                statusElement.textContent = playername + " zeichnet - Finde das Wort!";
            }else{
                statusElement.textContent = "Spiel: " + gamestatus;
            }
        }
    }
}
function updateRoundInfo(current, total) {
    if (roundDiv) {
        roundDiv.textContent = `Runde ${current}/${total}`;
    }
}

function showWordSelection(wordData) {
    if(isDrawingEnabled === false) return;
    overlay.style.display = "flex";

    header.style.display = "block";
    container.innerHTML = "";

    wordData.words.forEach(word => {
        const btn = document.createElement("button");
        btn.textContent = word;
        btn.onclick = () => {

            overlay.style.display = "none";
            container.innerHTML = "";
            header.style.display = "none";

            const msg = {
                type: "SET_WORD",
                word: word
            };
            statusElement.textContent ="zeichne " + word;
            socket.send(JSON.stringify(msg));
        };
        container.appendChild(btn);
    });
}

let remainingTimeTimer = 0;
/**
 * Berechnung des Timers mithilfe von ChatGPT
 * (mathematischer Anteil)
 */
function startTimerRound() {
    remainingTimeTimer = timePerDrawing;

    const timerDisplay = document.getElementById("timer");

    const minutes = Math.floor(remainingTimeTimer / 60);
    const seconds = remainingTimeTimer % 60;
    timerDisplay.textContent = `${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`;

    const countdown = setInterval(() => {
        remainingTimeTimer--;

        const minutes = Math.floor(remainingTimeTimer / 60);
        const seconds = remainingTimeTimer % 60;
        timerDisplay.textContent = `${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`;

        if (remainingTimeTimer <= 0) {
            clearInterval(countdown);
            const msg = {
                type: "NEXTPLAYER"
            };
        }
    }, 1000);
}

function activateWordGuessField(){
    inputField.disabled = false;
}

function submitWordGuess(){
    const inputField = document.getElementById("guessWordInput");
    const guessedWord = inputField.value.trim().toLowerCase();

    const message = {
        type: "WORDGUESS",
        word: guessedWord,
        time: remainingTimeTimer
    };
    if(!isDrawingEnabled){ //Zeichner selbst darf NICHT Raten!
        socket.send(JSON.stringify(message));
        inputField.value = "";
    }
}

function handleCorrectWordGuess(word) {
    const inputField = document.getElementById("guessWordInput");

    inputField.style.backgroundColor = "#c8e6c9";

    inputField.value = word + "ist richtig!";
    inputField.disabled = true;
}

//Zurück Button:
document.getElementById("backToLobbylistBtn").addEventListener("click", () => {
    console.log("Back To Lobbies");
    window.location.href = BASE_URL + "/lobbylist.html";
});
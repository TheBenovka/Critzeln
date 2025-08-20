/**
 * Canvas (Zeichenwand) Klasse enthält Elemente zur Verarbeitung und Zeichnen
 * auf der HTML Canvas.
 * author: Louis Pelster
 */
const canvas = document.getElementById("myCanvas");
const ctx = canvas.getContext("2d");

const pencilBtn = document.getElementById("pencilBtn"); //x
const eraseBtn = document.getElementById("eraserBtn"); //x


//Einstellungen für den Stift
ctx.strokeStyle = "black";
ctx.lineWidth = 2;

function clearCanvas() {
    ctx.clearRect(0, 0, canvas.width, canvas.height);
}

function beginPath(x, y) {
    ctx.beginPath();
    ctx.moveTo(x, y);
}

function beginDraw(x, y) {
    if (eraserActive) {
        ctx.globalCompositeOperation = 'destination-out'; // Radiermodus
        ctx.lineWidth = 30; //Dicke vom Radiergummi
    }
    if (pencilActive) {
        ctx.globalCompositeOperation = 'source-over';
        ctx.lineWidth = 2;
    }

    ctx.lineTo(x, y);
    ctx.stroke();
}

pencilBtn.addEventListener("click", () => {
    if(!isDrawingEnabled) return
    pencilActive = true; //negiert boolean
    eraserActive = false;

    pencilBtn.classList.add("active");
    eraseBtn.classList.remove("active");
});
eraseBtn.addEventListener("click", () => {
    if(!isDrawingEnabled) return
    eraserActive = true; //negiert boolean
    pencilActive = false;
    eraseBtn.classList.add("active");
    pencilBtn.classList.remove("active");
});

canvas.addEventListener("mousedown", (e) => {
    if (!isDrawingEnabled) return;
    drawing = true; //zeichnen jetzt erlaubt
    const x = e.offsetX;
    const y = e.offsetY;
    beginPath(x, y); //fuer Client selbst

    const msg = {
        type: "BEGIN",
        x: x,
        y: y
    };

    socket.send(JSON.stringify(msg));
});

canvas.addEventListener("mousemove", (e) => {
    if (!drawing || !isDrawingEnabled) return;

    const x = e.offsetX;
    const y = e.offsetY;

    beginDraw(x, y);
    if(eraserActive){
        const msg = {
            type: "ERASE",
            x: x,
            y: y
        };
        socket.send(JSON.stringify(msg));
    }
    if(pencilActive){
        const msg = {
            type: "DRAW",
            x: x,
            y: y
        };
        socket.send(JSON.stringify(msg));
    }
});

canvas.addEventListener("mouseup", () => {
    drawing = false;
});
canvas.addEventListener("mouseleave", () => {
    drawing = false;
});
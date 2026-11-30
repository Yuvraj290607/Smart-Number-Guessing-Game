
// SMART NUMBER GUESSING GAME - JAVA SERVLET CONNECTED

let maxNumber = 0;
let gameStarted = false;
let gameOver = false;
let gameCount = 0;

// RAILWAY SERVLET URL
const servletURL = "/GameServlet";

// HTML ELEMENTS
const rangeText = document.getElementById("range");
const userGuess = document.getElementById("userGuess");
const submitBtn = document.getElementById("submitBtn");
const message = document.getElementById("message");
const attemptsDisplay = document.getElementById("attempts");
const usedAttemptsDisplay = document.getElementById("usedAttempts");
const scoreDisplay = document.getElementById("score");
const winsDisplay = document.getElementById("wins");
const lossesDisplay = document.getElementById("losses");
const gameHistory = document.getElementById("gameHistory");

// SEND REQUEST TO SERVLET
async function sendRequest(data) {
    try {
        const response = await fetch(servletURL, {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: new URLSearchParams(data)
        });

        const responseText = await response.text();

        let result;

        try {
            result = JSON.parse(responseText);
        } catch (error) {
            console.error("Invalid server response:", responseText);
            throw new Error(
                "Server returned HTML instead of JSON. Check Servlet URL and server logs."
            );
        }

        if (!response.ok) {
            throw new Error(result.message || "Server error");
        }

        return result;

    } catch (error) {
        message.textContent = error.message;
        console.error("Servlet Error:", error);
        return null;
    }
}

// SELECT DIFFICULTY
async function selectDifficulty(level) {
    message.textContent = "Starting Game...";

    const result = await sendRequest({
        action: "start",
        difficulty: level
    });

    if (!result) return;

    maxNumber = level === 1 ? 50 : level === 2 ? 100 : 500;

    gameStarted = true;
    gameOver = false;

    userGuess.disabled = false;
    submitBtn.disabled = false;

    userGuess.value = "";
    userGuess.min = 1;
    userGuess.max = maxNumber;

    rangeText.textContent =
        "Guess a number between 1 and " + maxNumber;

    updateGame(result);
    userGuess.focus();
}

// CHECK GUESS
async function checkGuess() {
    if (!gameStarted || gameOver) {
        message.textContent = "Please select difficulty first!";
        return;
    }

    const value = userGuess.value.trim();
    const guess = Number(value);

    if (
        value === "" ||
        !Number.isInteger(guess) ||
        guess < 1 ||
        guess > maxNumber
    ) {
        message.textContent =
            "Enter a valid number between 1 and " + maxNumber;
        return;
    }

    submitBtn.disabled = true;

    const result = await sendRequest({
        action: "guess",
        guess: guess
    });

    if (!result) {
        submitBtn.disabled = false;
        return;
    }

    updateGame(result);
    userGuess.value = "";

    if (!result.gameOver) {
        userGuess.focus();
    }
}

// UPDATE GAME
function updateGame(data) {
    message.textContent = data.message;

    attemptsDisplay.textContent = data.attempts;
    usedAttemptsDisplay.textContent = data.usedAttempts;
    scoreDisplay.textContent = data.score;
    winsDisplay.textContent = data.wins;
    lossesDisplay.textContent = data.losses;

    gameStarted = data.started;
    gameOver = data.gameOver;

    if (data.gameOver) {
        userGuess.disabled = true;
        submitBtn.disabled = true;

        if (data.won) {
            message.textContent += " 🎉";
        } else {
            message.textContent +=
                " Correct Number: " + data.correctNumber;
        }

        gameCount++;

    } else {
        userGuess.disabled = false;
        submitBtn.disabled = false;
    }

    updateHistory(data.history);
}

// UPDATE GAME HISTORY
function updateHistory(history) {
    gameHistory.innerHTML = "";

    if (!history || history.length === 0) {
        const li = document.createElement("li");
        li.textContent = "No games played yet";
        gameHistory.appendChild(li);
        return;
    }

    history.forEach(function(item) {
        const li = document.createElement("li");
        li.textContent = item;
        gameHistory.appendChild(li);
    });
}

// RESTART GAME
function restartGame() {
    if (maxNumber === 0) {
        message.textContent = "Please select difficulty first!";
        return;
    }

    const selectedDifficulty =
        maxNumber === 50 ? 1 :
        maxNumber === 100 ? 2 : 3;

    selectDifficulty(selectedDifficulty);
}

// ENTER KEY
userGuess.addEventListener("keydown", function(event) {
    if (event.key === "Enter") {
        checkGuess();
    }
});

// SHOOTING STARS
const starContainer = document.querySelector(".shooting-stars");

function createShootingStar() {
    if (!starContainer) return;

    const star = document.createElement("div");

    star.classList.add("shooting-star");

    star.style.top = Math.random() * 70 + "%";
    star.style.left = (Math.random() * 100 + 20) + "%";

    star.style.animationDuration =
        (Math.random() * 2 + 2) + "s";

    star.style.animationDelay =
        (Math.random() * 0.5) + "s";

    starContainer.appendChild(star);

    setTimeout(function() {
        star.remove();
    }, 6000);
}

setInterval(createShootingStar, 1200);

// INITIAL SETTINGS
userGuess.disabled = true;
submitBtn.disabled = true;

scoreDisplay.textContent = 0;
winsDisplay.textContent = 0;
lossesDisplay.textContent = 0;

console.log("Smart Number Guessing Game Loaded!");
console.log("Railway Java Servlet Backend Connected!");
console.log("Galaxy Shooting Stars Activated!");
console.log("Moving Planets Activated!");


package com.guessinggame;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/GameServlet")
public class GameServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");

        HttpSession session = request.getSession();

        String action = request.getParameter("action");

        if (session.getAttribute("score") == null) {
            session.setAttribute("score", 0);
            session.setAttribute("wins", 0);
            session.setAttribute("losses", 0);
            session.setAttribute("gameHistory",
                    new ArrayList<String>());
        }

        if ("start".equals(action)) {

            startGame(request, response, session);

        } else if ("guess".equals(action)) {

            checkGuess(request, response, session);

        } else {

            sendError(response, "Invalid action",
                    HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    // START GAME

    private void startGame(HttpServletRequest request,
            HttpServletResponse response,
            HttpSession session) throws IOException {

        int difficulty;

        try {
            difficulty = Integer.parseInt(
                    request.getParameter("difficulty"));
        } catch (Exception e) {
            sendError(response, "Invalid difficulty",
                    HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        int maxNumber;
        int attempts;

        if (difficulty == 1) {
            maxNumber = 50;
            attempts = 10;

        } else if (difficulty == 2) {
            maxNumber = 100;
            attempts = 7;

        } else if (difficulty == 3) {
            maxNumber = 500;
            attempts = 5;

        } else {
            sendError(response, "Invalid difficulty",
                    HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        int secretNumber =
                (int) (Math.random() * maxNumber) + 1;

        session.setAttribute("secretNumber", secretNumber);
        session.setAttribute("maxNumber", maxNumber);
        session.setAttribute("attempts", attempts);
        session.setAttribute("usedAttempts", 0);
        session.setAttribute("gameStarted", true);

        sendStats(response, session,
                "Game Started! Good Luck!",
                false, false, 0, true);
    }

    // CHECK GUESS

    private void checkGuess(HttpServletRequest request,
            HttpServletResponse response,
            HttpSession session) throws IOException {

        Boolean started =
                (Boolean) session.getAttribute("gameStarted");

        if (started == null || !started) {
            sendError(response,
                    "Please start a new game first.",
                    HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        int guess;

        try {
            guess = Integer.parseInt(
                    request.getParameter("guess"));
        } catch (Exception e) {
            sendError(response,
                    "Please enter a valid number.",
                    HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        int secretNumber =
                (Integer) session.getAttribute("secretNumber");

        int maxNumber =
                (Integer) session.getAttribute("maxNumber");

        int attempts =
                (Integer) session.getAttribute("attempts");

        int usedAttempts =
                (Integer) session.getAttribute("usedAttempts");

        if (guess < 1 || guess > maxNumber) {
            sendError(response,
                    "Enter a number between 1 and " + maxNumber,
                    HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        attempts--;
        usedAttempts++;

        session.setAttribute("attempts", attempts);
        session.setAttribute("usedAttempts", usedAttempts);

        String message;
        boolean won = false;

        if (guess < secretNumber) {
            message = "Too Low! Try Again.";

        } else if (guess > secretNumber) {
            message = "Too High! Try Again.";

        } else {
            message = "Congratulations! You Won!";
            won = true;
        }

        boolean gameOver = won || attempts == 0;

        if (gameOver) {

            session.setAttribute("gameStarted", false);

            int score = (Integer) session.getAttribute("score");
            int wins = (Integer) session.getAttribute("wins");
            int losses = (Integer) session.getAttribute("losses");

            @SuppressWarnings("unchecked")
            List<String> history =
                    (List<String>) session.getAttribute("gameHistory");

            String result;

            if (won) {

                int points = 100 + (attempts * 10);

                score += points;
                wins++;

                result = "WIN - " + points + " points";

            } else {

                losses++;

                result = "LOSS - 0 points";
            }

            session.setAttribute("score", score);
            session.setAttribute("wins", wins);
            session.setAttribute("losses", losses);

            history.add(0, result +
                    " | Attempts Used: " + usedAttempts);

            if (history.size() > 10) {
                history.remove(history.size() - 1);
            }

            session.setAttribute("gameHistory", history);
        }

        sendStats(response, session, message,
                won, gameOver,
                gameOver && !won ? secretNumber : 0,
                !gameOver);
    }

    // SEND JSON RESPONSE

    private void sendStats(HttpServletResponse response,
            HttpSession session,
            String message,
            boolean won,
            boolean gameOver,
            int correctNumber,
            boolean started) throws IOException {

        int score = (Integer) session.getAttribute("score");
        int wins = (Integer) session.getAttribute("wins");
        int losses = (Integer) session.getAttribute("losses");
        int attempts = (Integer) session.getAttribute("attempts");
        int usedAttempts = (Integer) session.getAttribute("usedAttempts");

        @SuppressWarnings("unchecked")
        List<String> history =
                (List<String>) session.getAttribute("gameHistory");

        StringBuilder json = new StringBuilder();

        json.append("{");

        json.append("\"message\":\"")
                .append(escape(message)).append("\",");

        json.append("\"attempts\":").append(attempts).append(",");
        json.append("\"usedAttempts\":").append(usedAttempts).append(",");
        json.append("\"score\":").append(score).append(",");
        json.append("\"wins\":").append(wins).append(",");
        json.append("\"losses\":").append(losses).append(",");
        json.append("\"won\":").append(won).append(",");
        json.append("\"gameOver\":").append(gameOver).append(",");
        json.append("\"started\":").append(started).append(",");
        json.append("\"correctNumber\":").append(correctNumber).append(",");

        json.append("\"history\":[");

        for (int i = 0; i < history.size(); i++) {

            if (i > 0) {
                json.append(",");
            }

            json.append("\"")
                    .append(escape(history.get(i)))
                    .append("\"");
        }

        json.append("]}");

        response.getWriter().print(json.toString());
    }

    // ERROR RESPONSE

    private void sendError(HttpServletResponse response,
            String message, int status) throws IOException {

        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        response.getWriter().print(
                "{\"message\":\"" + escape(message) + "\"}");
    }

    // JSON ESCAPE

    private String escape(String value) {

        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}

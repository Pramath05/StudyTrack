package com.example;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** StudyTrack - simple student study task tracker (Java, no extra libraries). */
public class Main {
    private static final TaskStore STORE = new TaskStore();

    public static void main(String[] args) throws IOException {
        STORE.addTask("Revise DevOps unit 1", "DevOps");
        STORE.addTask("Practice 5 DSA problems", "DSA");

        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", Main::handleHome);
        server.createContext("/health", Main::handleHealth);
        server.createContext("/add", Main::handleAdd);
        server.createContext("/complete", Main::handleComplete);
        server.start();
        System.out.println("StudyTrack running at http://localhost:" + port);
    }

    private static void handleHome(HttpExchange exchange) throws IOException {
        if (!"/".equals(exchange.getRequestURI().getPath())) {
            send(exchange, 404, "text/plain", "Not Found");
            return;
        }
        StringBuilder rows = new StringBuilder();
        for (Task task : STORE.listTasks()) {
            String status = task.isDone() ? "Done" : "Pending";
            String button = task.isDone() ? ""
                    : "<form method=\"post\" action=\"/complete?id=" + task.getId()
                    + "\"><button type=\"submit\">Complete</button></form>";
            rows.append("<tr><td>").append(task.getId()).append("</td><td>")
                    .append(escape(task.getTitle())).append("</td><td>")
                    .append(escape(task.getSubject())).append("</td><td>")
                    .append(status).append("</td><td>").append(button)
                    .append("</td></tr>");
        }
        String html = "<!DOCTYPE html><html><head><title>StudyTrack</title></head><body>"
                + "<h1>StudyTrack - Student Study Task Tracker</h1>"
                + "<p>Progress: " + STORE.progressPercent() + "% completed</p>"
                + "<form method=\"post\" action=\"/add\">"
                + "<input name=\"title\" placeholder=\"Task title\" required> "
                + "<input name=\"subject\" placeholder=\"Subject\"> "
                + "<button type=\"submit\">Add Task</button></form>"
                + "<table border=\"1\" cellpadding=\"6\">"
                + "<tr><th>ID</th><th>Task</th><th>Subject</th><th>Status</th><th>Action</th></tr>"
                + rows + "</table></body></html>";
        send(exchange, 200, "text/html", html);
    }

    private static void handleHealth(HttpExchange exchange) throws IOException {
        send(exchange, 200, "application/json", "{\"status\":\"ok\",\"app\":\"StudyTrack\"}");
    }

    private static void handleAdd(HttpExchange exchange) throws IOException {
        Map<String, String> form = parseForm(new String(
                exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
        STORE.addTask(form.getOrDefault("title", ""), form.getOrDefault("subject", "General"));
        redirectHome(exchange);
    }

    private static void handleComplete(HttpExchange exchange) throws IOException {
        Map<String, String> query = parseForm(exchange.getRequestURI().getRawQuery());
        STORE.completeTask(Integer.parseInt(query.getOrDefault("id", "0")));
        redirectHome(exchange);
    }

    private static Map<String, String> parseForm(String data) {
        Map<String, String> map = new HashMap<>();
        if (data == null || data.isEmpty()) {
            return map;
        }
        for (String pair : data.split("&")) {
            String[] parts = pair.split("=", 2);
            String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
            String value = parts.length > 1
                    ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : "";
            map.put(key, value);
        }
        return map;
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static void redirectHome(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().set("Location", "/");
        exchange.sendResponseHeaders(303, -1);
        exchange.close();
    }

    private static void send(HttpExchange exchange, int code, String type, String body)
            throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", type);
        exchange.sendResponseHeaders(code, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}

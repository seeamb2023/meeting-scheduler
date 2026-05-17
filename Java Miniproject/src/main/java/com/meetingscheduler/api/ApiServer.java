package com.meetingscheduler.api;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import com.meetingscheduler.ApplicationContext;
import com.meetingscheduler.dto.BookingRequestDTO;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ApiServer {
    private final ApplicationContext ctx;
    private final HttpServer server;

    public ApiServer(int port, ApplicationContext context) throws IOException {
        this.ctx = context;
        this.server = HttpServer.create(new InetSocketAddress(port), 0);
        setupRoutes();
    }

    private void setupRoutes() {
        server.createContext("/api/rooms", this::handleGetRooms);
        server.createContext("/api/bookings/cancel", this::handleCancelBooking);
        server.createContext("/api/bookings", this::handleBookingsDispatch);
        server.createContext("/api/history", this::handleHistory);
    }

    /**
     * Dispatch handler for /api/bookings and any sub-paths.
     * Since HttpServer uses longest-prefix matching, /api/bookings/cancel
     * is registered separately above (it has a longer prefix and will match first).
     * This handler only receives requests that did NOT match /api/bookings/cancel.
     */
    private void handleBookingsDispatch(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();

        // Safety check: if a sub-path somehow ends up here, reject it
        if (path.equals("/api/bookings") || path.equals("/api/bookings/")) {
            handleCreateBooking(ex);
        } else {
            enableCors(ex);
            sendResponse(ex, 404, "{\"error\":\"Unknown endpoint: " + escapeJson(path) + "\"}");
        }
    }

    private void handleGetRooms(HttpExchange ex) throws IOException {
        enableCors(ex);
        if ("OPTIONS".equals(ex.getRequestMethod())) {
            ex.sendResponseHeaders(200, -1);
            ex.close();
            return;
        }

        String query = ex.getRequestURI().getRawQuery();
        String date = extractParam(query, "date", LocalDate.now().toString());
        String time = extractParam(query, "time", "10:00");
        String userId = extractParam(query, "userId", "USER");

        var status = ctx.getRoomController().getFloorMapStatus(
            "F0",
            LocalDate.parse(date),
            LocalTime.parse(time),
            userId
        );

        StringBuilder sb = new StringBuilder();
        sb.append("[");
        boolean first = true;
        for (var r : status) {
            if (!first) sb.append(",");
            first = false;
            sb.append("{")
                .append("\"roomNumber\":\"").append(escapeJson(r.getRoomNumber())).append("\",")
                .append("\"status\":\"").append(escapeJson(r.getStatus().toString())).append("\",")
                .append("\"colour\":\"").append(escapeJson(r.getColour())).append("\",")
                .append("\"capacity\":").append(r.getCapacity())
                .append("}");
        }
        sb.append("]");
        sendResponse(ex, 200, sb.toString());
    }

    private void handleCreateBooking(HttpExchange ex) throws IOException {
        enableCors(ex);
        if ("OPTIONS".equals(ex.getRequestMethod())) {
            ex.sendResponseHeaders(200, -1);
            ex.close();
            return;
        }

        if ("POST".equals(ex.getRequestMethod())) {
            String body = readBody(ex);
            try {
                Map<String, String> json = parseJson(body);
                BookingRequestDTO dto = new BookingRequestDTO(
                    json.get("userId"),
                    "F0",
                    json.get("roomNumber"),
                    LocalDate.parse(json.get("date")),
                    LocalTime.parse(json.get("startTime")),
                    json.get("title")
                );
                var booking = ctx.getBookingController().createBooking(dto);
                sendResponse(ex, 201, "{\"id\":\"" + escapeJson(booking.getId()) + "\",\"success\":true}");
            } catch (Exception e) {
                sendResponse(ex, 400, "{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
            }
        } else {
            sendResponse(ex, 405, "{\"error\":\"Method not allowed\"}");
        }
    }

    private void handleCancelBooking(HttpExchange ex) throws IOException {
        enableCors(ex);
        if ("OPTIONS".equals(ex.getRequestMethod())) {
            ex.sendResponseHeaders(200, -1);
            ex.close();
            return;
        }

        if ("POST".equals(ex.getRequestMethod())) {
            String body = readBody(ex);
            try {
                Map<String, String> json = parseJson(body);
                String bookingId = json.get("bookingId");
                String userId = json.get("userId");
                ctx.getBookingController().cancelBooking(bookingId, userId);
                sendResponse(ex, 200, "{\"success\":true}");
            } catch (Exception e) {
                sendResponse(ex, 400, "{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
            }
        } else {
            sendResponse(ex, 405, "{\"error\":\"Method not allowed\"}");
        }
    }

    private void handleHistory(HttpExchange ex) throws IOException {
        enableCors(ex);
        if ("OPTIONS".equals(ex.getRequestMethod())) {
            ex.sendResponseHeaders(200, -1);
            ex.close();
            return;
        }

        var bookings = ctx.getBookingService().getAllBookings();
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        boolean first = true;
        for (var b : bookings) {
            if (!first) sb.append(",");
            first = false;
            sb.append("{")
                .append("\"id\":\"").append(escapeJson(b.getId())).append("\",")
                .append("\"user\":\"").append(escapeJson(b.getRollOrEmpNumber())).append("\",")
                .append("\"room\":\"").append(escapeJson(b.getRoomNumber())).append("\",")
                .append("\"date\":\"").append(escapeJson(b.getDate().toString())).append("\",")
                .append("\"startTime\":\"").append(escapeJson(b.getStartTime().toString())).append("\",")
                .append("\"endTime\":\"").append(escapeJson(b.getEndTime().toString())).append("\",")
                .append("\"title\":\"").append(escapeJson(b.getTitle())).append("\",")
                .append("\"status\":\"").append(escapeJson(b.getStatus().toString())).append("\"")
                .append("}");
        }
        sb.append("]");
        sendResponse(ex, 200, sb.toString());
    }

    private String readBody(HttpExchange ex) throws IOException {
        InputStream in = ex.getRequestBody();
        byte[] bytes = in.readAllBytes();
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private Map<String, String> parseJson(String body) {
        Map<String, String> map = new HashMap<>();
        String trimmed = body.trim();
        if (trimmed.startsWith("{")) trimmed = trimmed.substring(1);
        if (trimmed.endsWith("}")) trimmed = trimmed.substring(0, trimmed.length() - 1);

        String[] parts = trimmed.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
        for (String part : parts) {
            int colon = part.indexOf(':');
            if (colon < 0) continue;
            String key = trimQuotes(part.substring(0, colon).trim());
            String value = trimQuotes(part.substring(colon + 1).trim());
            map.put(key, value);
        }
        return map;
    }

    private String trimQuotes(String text) {
        if (text.startsWith("\"") && text.endsWith("\"")) {
            text = text.substring(1, text.length() - 1);
        }
        return text.replace("\\\"", "\"").replace("\\\\", "\\");
    }

    private String escapeJson(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }

    private String extractParam(String query, String key, String defaultValue) {
        if (query == null || query.isEmpty()) return defaultValue;
        String[] parts = query.split("&");
        for (String part : parts) {
            if (part.startsWith(key + "=")) {
                return part.substring(key.length() + 1);
            }
        }
        return defaultValue;
    }

    private void enableCors(HttpExchange ex) {
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
    }

    private void sendResponse(HttpExchange ex, int code, String body) throws IOException {
        enableCors(ex);
        ex.getResponseHeaders().set("Content-Type", "application/json");
        byte[] response = body.getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(code, response.length);
        ex.getResponseBody().write(response);
        ex.close();
    }

    public void start() {
        server.setExecutor(null);
        server.start();
        System.out.println("API Server started on http://localhost:8080");
    }
}
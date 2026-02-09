package ru.netology;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

public class Server {
    private int port;
    private Map<String, Handler> handlers = new HashMap<>();

    public Server(int port) {
        this.port = port;
    }

    public void addHandler(String path, Handler handler) {
        handlers.put(path, handler);
    }

    public void start() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server started on port " + port);

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("New connection: " + socket.getInetAddress());

                new Thread(() -> handleConnection(socket)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleConnection(Socket socket) {
        try {
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), "UTF-8"));
            OutputStream outputStream = socket.getOutputStream();

            // Читаем первую строку запроса
            String requestLine = reader.readLine();
            if (requestLine == null) {
                socket.close();
                return;
            }

            System.out.println("Request: " + requestLine);

            Request request = new Request(requestLine);
            Response response = new Response(outputStream);

            // Находим хендлер по пути (без query параметров)
            Handler handler = handlers.get(request.getPath());
            if (handler != null) {
                handler.handle(request, response);
            } else {
                response.setStatusCode(404);
                response.setStatusMessage("Not Found");
                response.write("<h1>404 Not Found</h1>");
            }

            response.send();
            socket.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        Server server = new Server(8080);

        // Пример хендлера для /messages
        server.addHandler("/messages", (request, response) -> {
            response.write("<h1>Messages Page</h1>");

            // Получаем параметр "last"
            String lastParam = request.getQueryParam("last");
            if (lastParam != null) {
                response.write("<p>Last " + lastParam + " messages</p>");
            }

            // Получаем все параметры
            Map<String, String> params = request.getQueryParams();
            if (!params.isEmpty()) {
                response.write("<h2>Query Parameters:</h2>");
                response.write("<ul>");
                for (Map.Entry<String, String> entry : params.entrySet()) {
                    response.write("<li>" + entry.getKey() + " = " + entry.getValue() + "</li>");
                }
                response.write("</ul>");
            }
        });

        // Пример хендлера для /
        server.addHandler("/", (request, response) -> {
            response.write("<h1>Welcome to HTTP Server</h1>");
            response.write("<p>Try: <a href='/messages?last=10'>/messages?last=10</a></p>");
            response.write("<p>Or: <a href='/messages?last=5&offset=2'>/messages?last=5&offset=2</a></p>");
        });

        server.start();
    }
}
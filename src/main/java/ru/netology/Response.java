package ru.netology;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class Response {
    private OutputStream outputStream;
    private int statusCode = 200;
    private String statusMessage = "OK";
    private StringBuilder body = new StringBuilder();

    public Response(OutputStream outputStream) {
        this.outputStream = outputStream;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }

    public void setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
    }

    public void write(String content) {
        body.append(content);
    }

    public void send() throws IOException {
        String response = "HTTP/1.1 " + statusCode + " " + statusMessage + "\r\n";
        response += "Content-Type: text/html; charset=UTF-8\r\n";
        response += "Content-Length: " + body.toString().getBytes(StandardCharsets.UTF_8).length + "\r\n";
        response += "\r\n";
        response += body.toString();
        
        outputStream.write(response.getBytes(StandardCharsets.UTF_8));
        outputStream.flush();
    }
}

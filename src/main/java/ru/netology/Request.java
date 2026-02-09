package ru.netology;

import org.apache.http.NameValuePair;
import org.apache.http.client.utils.URLEncodedUtils;
import org.apache.http.message.BasicNameValuePair;

import java.nio.charset.StandardCharsets;
import java.util.*;
/**
 * Класс для парсинга HTTP-запроса с поддержкой query параметров.
 * Реализовано для домашнего задания 1.2 "Формы и форматы передачи данных".
 * Использует URLEncodedUtils из Apache HttpClient для обработки query строки.
 */
public class Request {
    private String method;
    private String uri;
    private String protocol;
    private String path;
    private Map<String, String> queryParams = new HashMap<>();

    public Request(String requestLine) {
        parseRequestLine(requestLine);
    }

    private void parseRequestLine(String requestLine) {
        String[] parts = requestLine.split(" ");
        if (parts.length >= 3) {
            this.method = parts[0];
            this.uri = parts[1];
            this.protocol = parts[2];
            
            parseUri();
        }
    }

    private void parseUri() {
        int queryStart = uri.indexOf('?');
        if (queryStart != -1) {
            this.path = uri.substring(0, queryStart);
            String queryString = uri.substring(queryStart + 1);
            parseQueryParams(queryString);
        } else {
            this.path = uri;
        }
    }

    private void parseQueryParams(String queryString) {
        List<NameValuePair> params = URLEncodedUtils.parse(queryString, StandardCharsets.UTF_8);
        for (NameValuePair param : params) {
            queryParams.put(param.getName(), param.getValue());
        }
    }

    public String getMethod() {
        return method;
    }

    public String getUri() {
        return uri;
    }

    public String getProtocol() {
        return protocol;
    }

    public String getPath() {
        return path;
    }

    /**
     * Возвращает значение параметра запроса по имени
     * @param name имя параметра
     * @return значение параметра или null, если параметр не найден
     */
    public String getQueryParam(String name) {
        return queryParams.get(name);
    }

    /**
     * Возвращает все параметры запроса
     * @return Map с параметрами запроса
     */
    public Map<String, String> getQueryParams() {
        return new HashMap<>(queryParams);
    }

    /**
     * Возвращает все параметры запроса в виде списка пар имя-значение
     * @return список пар имя-значение
     */
    public List<NameValuePair> getQueryParamsList() {
        List<NameValuePair> params = new ArrayList<>();
        for (Map.Entry<String, String> entry : queryParams.entrySet()) {
            params.add(new BasicNameValuePair(entry.getKey(), entry.getValue()));
        }
        return params;
    }

    @Override
    public String toString() {
        return "Request{" +
                "method='" + method + '\'' +
                ", uri='" + uri + '\'' +
                ", protocol='" + protocol + '\'' +
                ", path='" + path + '\'' +
                ", queryParams=" + queryParams +
                '}';
    }
}

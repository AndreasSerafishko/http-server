package ru.netology;

import org.junit.Test;
import static org.junit.Assert.*;

public class RequestTest {

    @Test
    public void testGetQueryParam() {
        Request request = new Request("GET /messages?last=10&offset=5 HTTP/1.1");
        
        assertEquals("10", request.getQueryParam("last"));
        assertEquals("5", request.getQueryParam("offset"));
        assertNull(request.getQueryParam("unknown"));
    }

    @Test
    public void testGetQueryParams() {
        Request request = new Request("GET /search?q=java&page=1 HTTP/1.1");
        
        var params = request.getQueryParams();
        
        assertEquals(2, params.size());
        assertEquals("java", params.get("q"));
        assertEquals("1", params.get("page"));
    }

    @Test
    public void testGetPathWithoutQuery() {
        Request request = new Request("GET /messages?last=10 HTTP/1.1");
        
        assertEquals("/messages", request.getPath());
    }

    @Test
    public void testGetPathWithNoQuery() {
        Request request = new Request("GET /messages HTTP/1.1");
        
        assertEquals("/messages", request.getPath());
        assertTrue(request.getQueryParams().isEmpty());
    }

    @Test
    public void testMultipleSameParams() {
        Request request = new Request("GET /test?a=1&a=2 HTTP/1.1");
        
        // URLEncodedUtils сохранит только последнее значение
        assertEquals("2", request.getQueryParam("a"));
    }
    
    @Test
    public void testEmptyQueryParams() {
        Request request = new Request("GET /test? HTTP/1.1");
        
        assertTrue(request.getQueryParams().isEmpty());
    }
    
    @Test
    public void testGetMethod() {
        Request request = new Request("POST /submit?name=test HTTP/1.1");
        
        assertEquals("POST", request.getMethod());
        assertEquals("test", request.getQueryParam("name"));
    }
}

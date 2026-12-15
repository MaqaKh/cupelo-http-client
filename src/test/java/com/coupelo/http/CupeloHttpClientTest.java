package com.coupelo.http;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import com.sun.net.httpserver.HttpServer;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CupeloHttpClientTest {

    private HttpServer server;

    @BeforeEach
    void startServer() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/hello", exchange -> {
            byte[] body = "hi".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void executeSendsRequestThroughApacheClient() throws Exception {
        String url = "http://127.0.0.1:" + server.getAddress().getPort() + "/hello";

        try (CupeloHttpClient client = CupeloHttpClient.create()) {
            String result = client.execute(new HttpGet(url),
                    response -> response.getCode() + ":" + EntityUtils.toString(response.getEntity()));

            assertEquals("200:hi", result);
        }
    }
}

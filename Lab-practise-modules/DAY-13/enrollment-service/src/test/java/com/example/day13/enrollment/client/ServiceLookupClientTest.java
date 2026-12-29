package com.example.day13.enrollment.client;

import com.example.day13.enrollment.config.ClientProperties;
import com.example.day13.enrollment.exception.ApiException;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assumptions.assumeNoException;

class ServiceLookupClientTest {

    @Test
    void notFoundIsAbsenceAndConnectionFailureIsDownstreamUnavailable() throws IOException {
        HttpServer server;
        try {
            server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        } catch (IOException ex) {
            assumeNoException("Loopback HTTP is not available in this environment", ex);
            return;
        }
        server.createContext("/students/4", exchange -> {
            byte[] body = "{}".getBytes();
            exchange.sendResponseHeaders(404, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.createContext("/courses/8", exchange -> {
            byte[] body = "{\"id\":8}".getBytes();
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        try {
            String base = "http://127.0.0.1:" + server.getAddress().getPort();
            ServiceLookupClient client = new ServiceLookupClient(WebClient.builder(), properties(base, base));
            assertThat(client.studentExists(4L)).isFalse();
            assertThat(client.courseExists(8L)).isTrue();
        } finally {
            server.stop(0);
        }

        HttpServer offlineServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        int offlinePort = offlineServer.getAddress().getPort();
        offlineServer.stop(0);
        ServiceLookupClient offline = new ServiceLookupClient(
                WebClient.builder(),
                properties("http://127.0.0.1:" + offlinePort, "http://127.0.0.1:" + offlinePort));
        assertThatThrownBy(() -> offline.studentExists(1L))
                .isInstanceOf(ApiException.class)
                .extracting("code")
                .isEqualTo("DOWNSTREAM_UNAVAILABLE");
    }

    private ClientProperties properties(String studentUrl, String courseUrl) {
        ClientProperties properties = new ClientProperties();
        properties.setStudentServiceUrl(studentUrl);
        properties.setCourseServiceUrl(courseUrl);
        properties.setTimeout(Duration.ofSeconds(2));
        return properties;
    }
}

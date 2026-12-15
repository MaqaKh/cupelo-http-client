package com.coupelo.http;

import java.io.Closeable;
import java.io.IOException;
import java.util.Objects;

import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ClassicHttpRequest;
import org.apache.hc.core5.http.io.HttpClientResponseHandler;

/**
 * Cupelo HTTP client: a wrapper on top of Apache HttpClient 5.
 *
 * <p>Apache HttpClient 5 ({@code org.apache.httpcomponents.client5:httpclient5}) is not
 * bundled with this library; the project using it must declare that dependency.
 */
public class CupeloHttpClient implements Closeable {

    private final CloseableHttpClient delegate;

    /**
     * Wraps an existing Apache HttpClient. Closing this client closes the delegate.
     *
     * @param delegate the Apache HttpClient to send requests with
     */
    public CupeloHttpClient(CloseableHttpClient delegate) {
        this.delegate = Objects.requireNonNull(delegate, "delegate");
    }

    /**
     * Creates a client backed by {@link HttpClients#createDefault()}.
     *
     * @return a new client
     */
    public static CupeloHttpClient create() {
        return new CupeloHttpClient(HttpClients.createDefault());
    }

    /**
     * Sends a request and turns the response into a value with the given handler.
     *
     * @param request the request to send
     * @param handler converts the response; the response is released after it returns
     * @param <T> the result type
     * @return the handler's result
     * @throws IOException if the request fails
     */
    public <T> T execute(ClassicHttpRequest request, HttpClientResponseHandler<? extends T> handler)
            throws IOException {
        return delegate.execute(request, handler);
    }

    @Override
    public void close() throws IOException {
        delegate.close();
    }
}

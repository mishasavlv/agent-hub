package com.servicewhale.agenthubmiddleware.service;

import org.springframework.http.HttpStatusCode;

public class ChatwootClientException extends RuntimeException {

    private final String url;
    private final Object requestBody;
    private final HttpStatusCode status;
    private final String responseBody;

    public ChatwootClientException(String message) {
        super(message);
        this.url = null;
        this.requestBody = null;
        this.status = null;
        this.responseBody = null;
    }

    public ChatwootClientException(String message, Throwable cause) {
        super(message, cause);
        this.url = null;
        this.requestBody = null;
        this.status = null;
        this.responseBody = null;
    }

    public ChatwootClientException(String message,
                                   Throwable cause,
                                   String url,
                                   Object requestBody,
                                   HttpStatusCode status,
                                   String responseBody) {
        super(message, cause);
        this.url = url;
        this.requestBody = requestBody;
        this.status = status;
        this.responseBody = responseBody;
    }

    public String getUrl() { return url; }
    public Object getRequestBody() { return requestBody; }
    public HttpStatusCode getStatus() { return status; }
    public String getResponseBody() { return responseBody; }
}

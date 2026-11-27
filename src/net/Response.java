package net;

import java.io.Serializable;

public class Response implements Serializable {
    private static final long serialVersionUID = 1L;

    private final boolean succes;
    private final String message;
    private final Object data;

    public Response(boolean succes, String message, Object data) {
        this.succes = succes;
        this.message = message;
        this.data = data;
    }

    public static Response ok(String message, Object data) { return new Response(true, message, data); }
    public static Response erreur(String message) { return new Response(false, message, null); }

    public boolean isSucces() { return succes; }
    public String getMessage() { return message; }
    public Object getData() { return data; }
}
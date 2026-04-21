package com.paytend.verification.api.domain;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.io.Serial;
import java.io.Serializable;

/**
 * Unified API response wrapper.
 * Local replacement for com.paytend.base.domain.R — no external dependency.
 */
public class R<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String code;

    private String message;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String detail;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private T body;

    private long ts;

    // ── static factories ────────────────────────────────────────────────

    public static <T> R<T> ok(T data) {
        R<T> r = new R<>();
        r.code = "000";
        r.message = "Success";
        r.body = data;
        r.ts = System.currentTimeMillis();
        return r;
    }

    public static <T> R<T> ok() {
        return ok(null);
    }

    public static <T> R<T> fail(String code, String message) {
        R<T> r = new R<>();
        r.code = code;
        r.message = message;
        r.ts = System.currentTimeMillis();
        return r;
    }

    public static <T> R<T> fail(String message) {
        return fail("001", message);
    }

    public static <T> R<T> badRequest(String detail) {
        R<T> r = fail("008", "Malformed or invalid request");
        r.detail = detail;
        return r;
    }

    // ── accessors ───────────────────────────────────────────────────────

    public String getCode()    { return code; }
    public String getMessage() { return message; }
    public String getDetail()  { return detail; }
    public T      getBody()    { return body; }
    public long   getTs()      { return ts; }

    public void setCode(String code)       { this.code = code; }
    public void setMessage(String message) { this.message = message; }
    public void setDetail(String detail)   { this.detail = detail; }
    public void setBody(T body)            { this.body = body; }
    public void setTs(long ts)             { this.ts = ts; }
}

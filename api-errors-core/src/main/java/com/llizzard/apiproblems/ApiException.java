package com.llizzard.apiproblems;

import java.util.Map;

public class ApiException extends RuntimeException {
    private final ErrorCode errorCode;
    private final String detail;
    private final Map<String,Object> meta;

    public ApiException(ErrorCode code, String detail) { this(code, detail, Map.of()); }
    public ApiException(ErrorCode code, String detail, Map<String,Object> meta) {
        super(detail); this.errorCode = code; this.detail = detail; this.meta = meta;
    }
    public ErrorCode errorCode() { return errorCode; }
    public String detail() { return detail; }
    public Map<String,Object> meta() { return meta; }
}

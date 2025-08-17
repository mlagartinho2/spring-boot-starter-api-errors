package com.llizzard.apiproblems;

import org.springframework.http.ProblemDetail;
import java.net.URI;

public final class ProblemFactory {
    private ProblemFactory() {}
    public static ProblemDetail from(ErrorCode code, String detail, URI instance, String incidentId) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(code.status(), detail);
        pd.setTitle(code.title());
        pd.setType(URI.create("about:blank"));
        if (instance != null) pd.setInstance(instance);
        pd.setProperty("code", code.code());
        if (incidentId != null) pd.setProperty("incidentId", incidentId);
        return pd;
    }
}

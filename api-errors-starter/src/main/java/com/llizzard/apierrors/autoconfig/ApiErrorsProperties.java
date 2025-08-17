package com.llizzard.apierrors.autoconfig;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "api.errors")
public class ApiErrorsProperties {
    private boolean exposeStacktrace = false;
    private String requestIdHeader = "X-Request-Id";
    private Aspect aspect = new Aspect();
    public static class Aspect { private boolean enabled = true; public boolean isEnabled(){return enabled;} public void setEnabled(boolean e){this.enabled=e;} }
    public boolean isExposeStacktrace(){return exposeStacktrace;}
    public void setExposeStacktrace(boolean e){this.exposeStacktrace=e;}
    public String getRequestIdHeader(){return requestIdHeader;}
    public void setRequestIdHeader(String h){this.requestIdHeader=h;}
    public Aspect getAspect(){return aspect;}
}
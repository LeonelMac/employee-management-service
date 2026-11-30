package com.example.employee.infrastructure.logging;
import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.*;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;
import java.util.UUID;
import java.util.regex.Pattern;
@Provider @PreMatching @Priority(Priorities.AUTHENTICATION - 100)
public class RequestLoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {
    private static final Logger LOG=Logger.getLogger(RequestLoggingFilter.class);
    private static final String ID="X-Correlation-ID";
    private static final Pattern SAFE_ID=Pattern.compile("[A-Za-z0-9._-]{1,64}");
    @Override public void filter(ContainerRequestContext request) {
        String supplied=request.getHeaderString(ID);
        String id=supplied!=null && SAFE_ID.matcher(supplied).matches()?supplied:UUID.randomUUID().toString();
        request.setProperty(ID,id); request.setProperty("startNanos",System.nanoTime());
    }
    @Override public void filter(ContainerRequestContext request,ContainerResponseContext response) {
        Object id=request.getProperty(ID); Object start=request.getProperty("startNanos");
        if(id==null || !(start instanceof Long nanos)) return;
        response.getHeaders().putSingle(ID,id);
        String path=request.getUriInfo().getPath().replaceAll("[\\p{Cntrl}]", "_");
        LOG.infof("correlationId=%s method=%s path=%s status=%d durationMs=%d",id,request.getMethod(),path,response.getStatus(),(System.nanoTime()-nanos)/1_000_000);
    }
}

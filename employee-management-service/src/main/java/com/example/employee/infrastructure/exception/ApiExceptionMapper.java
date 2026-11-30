package com.example.employee.infrastructure.exception;
import com.example.employee.domain.exception.*;
import jakarta.persistence.OptimisticLockException;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.*;
import jakarta.ws.rs.ext.*;
import org.jboss.logging.Logger;
import java.util.Map;
@Provider
public class ApiExceptionMapper implements ExceptionMapper<Exception> {
    private static final Logger LOG=Logger.getLogger(ApiExceptionMapper.class);
    @Context UriInfo uri;
    @Override public Response toResponse(Exception ex) {
        int status; String code; String detail;
        if(ex instanceof InvalidEmployeeException || ex instanceof ConstraintViolationException) {
            status=400; code="INVALID_REQUEST"; detail=ex instanceof InvalidEmployeeException ? ex.getMessage() : "Request validation failed";
        } else if(ex instanceof EmployeeNotFoundException) { status=404; code="EMPLOYEE_NOT_FOUND"; detail=ex.getMessage();
        } else if(ex instanceof OptimisticLockException) { status=409; code="CONCURRENT_UPDATE"; detail="Employee was modified concurrently";
        } else if(ex instanceof org.hibernate.exception.JDBCConnectionException) { status=503; code="DATABASE_UNAVAILABLE"; detail="Service temporarily unavailable"; LOG.error("Database connection failure",ex);
        } else if(ex instanceof WebApplicationException web) {
            status=web.getResponse().getStatus(); code="HTTP_"+status; detail="Request could not be completed";
            if(status>=500) LOG.error("HTTP failure",ex);
            var builder=Response.fromResponse(web.getResponse());
            return builder.type("application/problem+json").entity(problem(status,code,detail)).build();
        } else { status=500; code="INTERNAL_ERROR"; detail="Unexpected server error"; LOG.error("Unexpected request failure",ex); }
        return Response.status(status).type("application/problem+json").entity(problem(status,code,detail)).build();
    }
    private Map<String,Object> problem(int status,String code,String detail) {
        return Map.of("type","about:blank","title",Response.Status.fromStatusCode(status)!=null?Response.Status.fromStatusCode(status).getReasonPhrase():"Error",
                "status",status,"code",code,"detail",detail,"instance",uri.getRequestUri().getPath());
    }
}

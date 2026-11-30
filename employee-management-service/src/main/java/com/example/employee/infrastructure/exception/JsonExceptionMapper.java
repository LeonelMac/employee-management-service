package com.example.employee.infrastructure.exception;
import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.*;
import java.util.Map;
@Provider
public class JsonExceptionMapper implements ExceptionMapper<JsonProcessingException> {
    @Override public Response toResponse(JsonProcessingException error) {
        return Response.status(400).type("application/problem+json").entity(Map.of("type","about:blank","title","Bad Request","status",400,
            "code","INVALID_JSON","detail","Malformed JSON or invalid field type")).build();
    }
}

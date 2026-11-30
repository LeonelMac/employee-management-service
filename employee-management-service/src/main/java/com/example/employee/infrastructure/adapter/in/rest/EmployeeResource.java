package com.example.employee.infrastructure.adapter.in.rest;
import com.example.employee.application.port.in.*;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import jakarta.validation.constraints.*;
import java.time.Clock;
import java.util.List;
@Path("/employees") @Produces(MediaType.APPLICATION_JSON) @Consumes(MediaType.APPLICATION_JSON)
public class EmployeeResource {
    private final EmployeeQuery query; private final EmployeeMutation mutation;
    private final EmployeeRequestMapper mapper; private final Clock clock;
    @Inject public EmployeeResource(EmployeeQuery query,EmployeeMutation mutation,EmployeeRequestMapper mapper,Clock clock) {
        this.query=query; this.mutation=mutation; this.mapper=mapper; this.clock=clock;
    }
    @GET @RolesAllowed({"READER","ADMIN"})
    public List<EmployeeResponse> list(@QueryParam("page") @Min(0) Integer page,@QueryParam("size") @Min(1) @Max(200) Integer size) {
        return query.list(page,size).stream().map(e -> EmployeeResponse.from(e,clock)).toList();
    }
    @GET @Path("/search") @RolesAllowed({"READER","ADMIN"})
    public List<EmployeeResponse> search(@QueryParam("name") @NotBlank String name,@QueryParam("page") Integer page,@QueryParam("size") Integer size) {
        return query.search(name,page,size).stream().map(e -> EmployeeResponse.from(e,clock)).toList();
    }
    @GET @Path("/{id}") @RolesAllowed({"READER","ADMIN"})
    public EmployeeResponse get(@PathParam("id") @Positive long id) { return EmployeeResponse.from(query.get(id),clock); }
    @POST @Transactional @RolesAllowed("ADMIN")
    public Response create(JsonNode body,@Context UriInfo uri) {
        var result=mutation.create(mapper.create(body)).stream().map(e -> EmployeeResponse.from(e,clock)).toList();
        var response=Response.status(Response.Status.CREATED).entity(result);
        if(result.size()==1) response.location(uri.getAbsolutePathBuilder().path(result.get(0).id().toString()).build());
        return response.build();
    }
    @PUT @Path("/{id}") @Transactional @RolesAllowed("ADMIN")
    public EmployeeResponse update(@PathParam("id") @Positive long id,JsonNode body) { return EmployeeResponse.from(mutation.update(id,mapper.update(body)),clock); }
    @DELETE @Path("/{id}") @Transactional @RolesAllowed("ADMIN")
    public Response delete(@PathParam("id") @Positive long id) { mutation.delete(id); return Response.noContent().build(); }
}

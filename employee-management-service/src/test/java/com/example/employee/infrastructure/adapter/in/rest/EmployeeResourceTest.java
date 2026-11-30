package com.example.employee.infrastructure.adapter.in.rest;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
@QuarkusTest
class EmployeeResourceTest {
    private static final String VALID="{\"firstName\":\"Lucia\",\"lastName\":\"Lopez\",\"gender\":\"FEMALE\",\"birthDate\":\"28-11-2000\",\"position\":\"Engineer\"}";
    @Test @TestSecurity(user="admin",roles="ADMIN") void lifecycle() {
        long id=given().contentType("application/json").body(VALID).post("/employees").then().statusCode(201).header("X-Correlation-ID",notNullValue()).extract().jsonPath().getLong("[0].id");
        given().get("/employees/"+id).then().statusCode(200).body("firstName",equalTo("Lucia"));
        given().contentType("application/json").body("{\"position\":\"Architect\"}").put("/employees/"+id).then().statusCode(200).body("position",equalTo("Architect")).body("firstName",equalTo("Lucia"));
        given().queryParam("name","lUc").get("/employees/search").then().statusCode(200).body("id",hasItem((int)id));
        given().queryParam("page",0).queryParam("size",10).get("/employees").then().statusCode(200);
        given().delete("/employees/"+id).then().statusCode(204);
        given().get("/employees/"+id).then().statusCode(404);
    }
    @Test @TestSecurity(user="admin",roles="ADMIN") void batch() {
        given().contentType("application/json").body("["+VALID+","+VALID+"]").post("/employees").then().statusCode(201).body("size()",equalTo(2));
    }
    @Test @TestSecurity(user="admin",roles="ADMIN") void invalidBatchDoesNotInsert() {
        String unique=VALID.replace("Lucia","RollbackUnique");
        given().contentType("application/json").body("["+unique+",{}]").post("/employees").then().statusCode(400);
        given().queryParam("name","RollbackUnique").get("/employees/search").then().statusCode(200).body("size()",equalTo(0));
    }
    @Test @TestSecurity(user="admin",roles="ADMIN") void rejectsInvalidDates() { given().contentType("application/json").body(VALID.replace("28-11-2000","31-02-2000")).post("/employees").then().statusCode(400); }
    @Test @TestSecurity(user="reader",roles="READER") void readerCannotWrite() { given().contentType("application/json").body(VALID).post("/employees").then().statusCode(403); }
    @Test @TestSecurity(user="reader",roles="READER") void readerCanRead() { given().get("/employees").then().statusCode(200); }
    @Test void rejectsAnonymous() { given().get("/employees").then().statusCode(401); }
    @Test void health() { given().get("/q/health").then().statusCode(200); }
}

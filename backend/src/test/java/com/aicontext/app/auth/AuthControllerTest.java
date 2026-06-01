package com.aicontext.app.auth;

import com.aicontext.app.AbstractIntegrationTest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;

class AuthControllerTest extends AbstractIntegrationTest {

    @Test
    void register_and_login_success() {
        // Register
        String token = RestAssured.given()
                .contentType(ContentType.JSON)
                .body("""
                        {"email":"test@example.com","password":"password123","displayName":"Test User"}
                        """)
                .post("/api/auth/register")
                .then()
                .statusCode(201)
                .body("success", is(true))
                .body("data.token", notNullValue())
                .body("data.email", equalTo("test@example.com"))
                .extract().path("data.token");

        // Login with the same credentials
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body("""
                        {"email":"test@example.com","password":"password123"}
                        """)
                .post("/api/auth/login")
                .then()
                .statusCode(200)
                .body("success", is(true))
                .body("data.token", notNullValue());
    }

    @Test
    void register_duplicate_email_returns_409() {
        String body = """
                {"email":"dup@example.com","password":"password123"}
                """;
        RestAssured.given().contentType(ContentType.JSON).body(body).post("/api/auth/register")
                .then().statusCode(201);
        RestAssured.given().contentType(ContentType.JSON).body(body).post("/api/auth/register")
                .then().statusCode(409);
    }

    @Test
    void login_wrong_password_returns_401() {
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body("""
                        {"email":"nobody@example.com","password":"wrong"}
                        """)
                .post("/api/auth/login")
                .then()
                .statusCode(401);
    }

    @Test
    void protected_endpoint_without_token_returns_403() {
        RestAssured.given()
                .get("/api/projects")
                .then()
                .statusCode(403);
    }
}

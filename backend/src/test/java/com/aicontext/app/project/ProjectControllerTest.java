package com.aicontext.app.project;

import com.aicontext.app.AbstractIntegrationTest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;

class ProjectControllerTest extends AbstractIntegrationTest {

    private String token;

    @BeforeEach
    void registerAndLogin() {
        try {
            token = RestAssured.given()
                    .contentType(ContentType.JSON)
                    .body("""
                            {"email":"proj@example.com","password":"password123"}
                            """)
                    .post("/api/auth/register")
                    .then()
                    .extract().path("data.token");
        } catch (Exception e) {
            token = RestAssured.given()
                    .contentType(ContentType.JSON)
                    .body("""
                            {"email":"proj@example.com","password":"password123"}
                            """)
                    .post("/api/auth/login")
                    .then()
                    .extract().path("data.token");
        }
    }

    @Test
    void create_and_list_projects() {
        // Create
        String projectId = RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body("""
                        {"name":"My Test Project","description":"Testing","platform":"claude"}
                        """)
                .post("/api/projects")
                .then()
                .statusCode(201)
                .body("data.name", equalTo("My Test Project"))
                .body("data.platform", equalTo("claude"))
                .extract().path("data.id");

        // List
        RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .get("/api/projects")
                .then()
                .statusCode(200)
                .body("data", hasSize(greaterThanOrEqualTo(1)))
                .body("data[0].name", equalTo("My Test Project"));

        // Get by id
        RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .get("/api/projects/" + projectId)
                .then()
                .statusCode(200)
                .body("data.id", equalTo(projectId));

        // Delete
        RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .delete("/api/projects/" + projectId)
                .then()
                .statusCode(204);

        // Verify deleted
        RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .get("/api/projects/" + projectId)
                .then()
                .statusCode(404);
    }

    @Test
    void cannot_access_another_users_project() {
        String projectId = RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body("""
                        {"name":"Private Project"}
                        """)
                .post("/api/projects")
                .then()
                .extract().path("data.id");

        // Register a second user
        String otherToken = RestAssured.given()
                .contentType(ContentType.JSON)
                .body("""
                        {"email":"other@example.com","password":"password123"}
                        """)
                .post("/api/auth/register")
                .then()
                .extract().path("data.token");

        // Other user should get 404
        RestAssured.given()
                .header("Authorization", "Bearer " + otherToken)
                .get("/api/projects/" + projectId)
                .then()
                .statusCode(404);
    }
}

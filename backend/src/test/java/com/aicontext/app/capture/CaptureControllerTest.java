package com.aicontext.app.capture;

import com.aicontext.app.AbstractIntegrationTest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.hamcrest.Matchers.*;

class CaptureControllerTest extends AbstractIntegrationTest {

    private String token;
    private String projectId;

    @BeforeEach
    void setup() {
        try {
            token = RestAssured.given()
                    .contentType(ContentType.JSON)
                    .body("""
                            {"email":"capture@example.com","password":"password123"}
                            """)
                    .post("/api/auth/register")
                    .then().extract().path("data.token");
        } catch (Exception e) {
            token = RestAssured.given()
                    .contentType(ContentType.JSON)
                    .body("""
                            {"email":"capture@example.com","password":"password123"}
                            """)
                    .post("/api/auth/login")
                    .then().extract().path("data.token");
        }

        projectId = RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body("""
                        {"name":"Capture Test Project","platform":"claude"}
                        """)
                .post("/api/projects")
                .then().extract().path("data.id");
    }

    @Test
    void capture_event_creates_conversation_and_event() {
        String eventId = RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "projectId": "%s",
                          "platform": "claude",
                          "conversationId": "ext-conv-001",
                          "conversationTitle": "Debugging session",
                          "eventType": "USER_MESSAGE",
                          "content": "How do I fix this NullPointerException?",
                          "capturedAt": "%s"
                        }
                        """.formatted(projectId, Instant.now()))
                .post("/api/events")
                .then()
                .statusCode(201)
                .body("success", is(true))
                .body("data", notNullValue())
                .extract().path("data");

        // Verify conversation was created
        RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .get("/api/projects/" + projectId + "/conversations")
                .then()
                .statusCode(200)
                .body("data", hasSize(1))
                .body("data[0].title", equalTo("Debugging session"))
                .body("data[0].platform", equalTo("claude"));

        // Capture an AI response in the same conversation
        RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "projectId": "%s",
                          "platform": "claude",
                          "conversationId": "ext-conv-001",
                          "eventType": "AI_RESPONSE",
                          "content": "Check if the object is initialized before calling methods on it.",
                          "capturedAt": "%s"
                        }
                        """.formatted(projectId, Instant.now()))
                .post("/api/events")
                .then()
                .statusCode(201);

        // Get the conversation id from the first capture
        String convId = RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .get("/api/projects/" + projectId + "/conversations")
                .then().extract().path("data[0].id");

        // Verify both events are retrievable
        RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .get("/api/projects/" + projectId + "/conversations/" + convId + "/events")
                .then()
                .statusCode(200)
                .body("data", hasSize(2))
                .body("data[0].eventType", equalTo("USER_MESSAGE"))
                .body("data[0].sequenceNum", equalTo(1))
                .body("data[1].eventType", equalTo("AI_RESPONSE"))
                .body("data[1].sequenceNum", equalTo(2));
    }

    @Test
    void capture_to_unknown_project_returns_404() {
        RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "projectId": "00000000-0000-0000-0000-000000000000",
                          "platform": "claude",
                          "conversationId": "conv-x",
                          "eventType": "USER_MESSAGE",
                          "content": "hello"
                        }
                        """)
                .post("/api/events")
                .then()
                .statusCode(404);
    }
}

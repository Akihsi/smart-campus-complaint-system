package com.smartcampus.complaint.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcampus.complaint.repository.ComplaintRepository;
import com.smartcampus.complaint.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** End-to-end API tests: controller -> service -> repository -> H2. */
@SpringBootTest
@AutoConfigureMockMvc
class ComplaintApiIntegrationTest {

    // Deliberately NOT @Transactional: each request commits on its own, exactly like production,
    // so lazy-loading mistakes in the controller layer would show up here.

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper json;
    @Autowired
    private ComplaintRepository complaintRepository;
    @Autowired
    private StudentRepository studentRepository;

    @BeforeEach
    void cleanDatabase() {
        complaintRepository.deleteAll();
        studentRepository.deleteAll();
    }

    // ---- helpers ------------------------------------------------------------

    private String registerAndLogin() throws Exception {
        String id = UUID.randomUUID().toString().substring(0, 8);
        String email = id + "@example.com";
        mvc.perform(post("/api/students/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Asha\",\"rollNumber\":\"R" + id + "\",\"email\":\"" + email + "\",\"password\":\"secret123\"}"))
                .andExpect(status().isCreated());
        return login("/api/auth/student/login", email, "secret123");
    }

    private String adminToken() throws Exception {
        return login("/api/auth/admin/login", "admin", "admin123");
    }

    private String login(String url, String identifier, String password) throws Exception {
        MvcResult result = mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identifier\":\"" + identifier + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", not(emptyString())))
                .andReturn();
        JsonNode node = json.readTree(result.getResponse().getContentAsString());
        return node.get("token").asText();
    }

    private long submitComplaint(String token, String category) throws Exception {
        MvcResult result = mvc.perform(post("/api/complaints")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Projector broken\",\"description\":\"Projector in room 12 does not turn on\","
                                + "\"category\":\"" + category + "\",\"location\":\"Block B, Room 12\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("SUBMITTED")))
                .andReturn();
        return json.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    // ---- tests --------------------------------------------------------------

    @Test
    @DisplayName("Registration validates input and rejects duplicates")
    void registrationValidation() throws Exception {
        mvc.perform(post("/api/students/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"rollNumber\":\"R1\",\"email\":\"not-an-email\",\"password\":\"123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", not(emptyString())));

        String body = "{\"name\":\"Asha\",\"rollNumber\":\"DUP1\",\"email\":\"dup@example.com\",\"password\":\"secret123\"}";
        mvc.perform(post("/api/students/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/students/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Login with a wrong password returns 401")
    void wrongPassword() throws Exception {
        mvc.perform(post("/api/auth/admin/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identifier\":\"admin\",\"password\":\"nope\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Protected endpoints require a login")
    void requiresLogin() throws Exception {
        mvc.perform(get("/api/complaints/mine")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/stats")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Students cannot use admin endpoints; admins cannot use student endpoints")
    void roleSeparation() throws Exception {
        String student = registerAndLogin();
        String admin = adminToken();

        mvc.perform(get("/api/admin/complaints").header("Authorization", "Bearer " + student))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/complaints/mine").header("Authorization", "Bearer " + admin))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Complaint submission validates the request body")
    void submissionValidation() throws Exception {
        String token = registerAndLogin();
        mvc.perform(post("/api/complaints").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"description\":\"short\",\"category\":\"WIFI_CONNECTIVITY\",\"location\":\"\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/complaints").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"T\",\"description\":\"long enough description\",\"category\":\"NOT_A_CATEGORY\",\"location\":\"x\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Full flow: student submits, admin updates, student sees the new status")
    void fullFlow() throws Exception {
        String student = registerAndLogin();
        String admin = adminToken();

        long id = submitComplaint(student, "CLASSROOM_INFRASTRUCTURE");

        mvc.perform(get("/api/complaints/mine").header("Authorization", "Bearer " + student))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is((int) id)));

        mvc.perform(patch("/api/admin/complaints/" + id + "/status").header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"IN_PROGRESS\",\"remarks\":\"Technician assigned\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("IN_PROGRESS")));

        mvc.perform(get("/api/complaints/" + id).header("Authorization", "Bearer " + student))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("IN_PROGRESS")))
                .andExpect(jsonPath("$.adminRemarks", is("Technician assigned")));

        mvc.perform(patch("/api/admin/complaints/" + id + "/status").header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"RESOLVED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resolvedAt", notNullValue()));

        // resolved complaints cannot be reopened
        mvc.perform(patch("/api/admin/complaints/" + id + "/status").header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"IN_PROGRESS\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Another student's complaint returns 404")
    void otherStudentsComplaintHidden() throws Exception {
        String owner = registerAndLogin();
        String other = registerAndLogin();
        long id = submitComplaint(owner, "CAMPUS_FACILITIES");

        mvc.perform(get("/api/complaints/" + id).header("Authorization", "Bearer " + other))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Admin dashboard lists, filters and counts complaints")
    void adminDashboard() throws Exception {
        String student = registerAndLogin();
        String admin = adminToken();
        long wifi = submitComplaint(student, "WIFI_CONNECTIVITY");
        submitComplaint(student, "ELECTRICITY_WATER");

        mvc.perform(patch("/api/admin/complaints/" + wifi + "/status").header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"RESOLVED\"}"))
                .andExpect(status().isOk());

        mvc.perform(get("/api/admin/complaints").param("category", "WIFI_CONNECTIVITY")
                        .header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].status", is("RESOLVED")));

        mvc.perform(get("/api/admin/stats").header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(2)))
                .andExpect(jsonPath("$.submitted", is(1)))
                .andExpect(jsonPath("$.resolved", is(1)));
    }

    @Test
    @DisplayName("Logout invalidates the token")
    void logout() throws Exception {
        String token = registerAndLogin();
        mvc.perform(post("/api/auth/logout").header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/complaints/mine").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Meta endpoints are public and list categories")
    void meta() throws Exception {
        mvc.perform(get("/api/meta/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)));
    }
}

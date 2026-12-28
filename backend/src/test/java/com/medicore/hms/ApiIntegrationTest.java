package com.medicore.hms;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:test;DB_CLOSE_DELAY=-1",
        "app.seed-demo=true"
})
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper json;

    @Autowired
    Clock clock;

    @Test
    void anonymousUsersAreRejected() throws Exception {
        mvc.perform(get("/api/doctors")).andExpect(status().isUnauthorized());
    }

    @Test
    void rolesCannotCrossPortals() throws Exception {
        String patient = login("patient@medicore.demo");
        mvc.perform(get("/api/admin/dashboard").header("Authorization", patient))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/doctor/appointments").header("Authorization", patient))
                .andExpect(status().isForbidden());
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@medicore.demo\",\"password\":\"nope\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void aSlotCanOnlyBeBookedOnce() throws Exception {
        LocalDate date = LocalDate.now(clock).plusDays(7);
        if (date.getDayOfWeek() == DayOfWeek.SUNDAY) {
            date = date.plusDays(1);
        }
        String booking = json.writeValueAsString(
                Map.of("doctorId", 5, "date", date.toString(), "time", "16:00"));

        mvc.perform(post("/api/patient/appointments").header("Authorization", login("patient@medicore.demo"))
                        .contentType(MediaType.APPLICATION_JSON).content(booking))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.paymentStatus").value("PENDING"));

        mvc.perform(post("/api/patient/appointments").header("Authorization", login("sneha@medicore.demo"))
                        .contentType(MediaType.APPLICATION_JSON).content(booking))
                .andExpect(status().isConflict());
    }

    @Test
    void adminApprovesLeaveOnce() throws Exception {
        String admin = login("admin@medicore.demo");
        String approve = "{\"approve\":true}";
        mvc.perform(post("/api/admin/leaves/1/decision").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content(approve))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
        mvc.perform(post("/api/admin/leaves/1/decision").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content(approve))
                .andExpect(status().isConflict());
    }

    private String login(String email) throws Exception {
        var res = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("email", email, "password", "Demo@1234"))))
                .andExpect(status().isOk())
                .andReturn().getResponse();
        return "Bearer " + res.getCookie("medicore_token").getValue();
    }
}

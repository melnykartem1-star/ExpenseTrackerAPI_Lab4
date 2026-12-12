package org.my.expensetrackerapi;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.my.expensetrackerapi.entity.Role;
import org.my.expensetrackerapi.entity.User;
import org.my.expensetrackerapi.repository.AccountRepository;
import org.my.expensetrackerapi.repository.CategoryRepository;
import org.my.expensetrackerapi.repository.RecordRepository;
import org.my.expensetrackerapi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthAndSecurityIntegrationTest {

    @TestConfiguration
    static class FixedClockConfig {
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(Instant.parse("2026-10-05T12:00:00Z"), ZoneOffset.UTC);
        }
    }

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private CategoryRepository categoryRepository;
    @Autowired private RecordRepository recordRepository;
    @Autowired private AccountRepository accountRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @BeforeEach
    void cleanDb() {
        recordRepository.deleteAll();
        accountRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void healthzLive_shouldReturnFrozenTimestamp() throws Exception {
        mockMvc.perform(get("/healthz/live"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("alive"))
                .andExpect(jsonPath("$.timestamp").value("2026-10-05T12:00:00Z"));
    }

    @Test
    void healthzReady_shouldReturnReady() throws Exception {
        mockMvc.perform(get("/healthz/ready"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ready"));
    }

    @Test
    void registerAndLogin_shouldHashPasswordWithArgon2AndIssueJwt() throws Exception {
        mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Artem","username":"artem_kpi","password":"StrongPassword123"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("artem_kpi"))
                .andExpect(jsonPath("$.role").value("user"));

        User saved = userRepository.findByUsername("artem_kpi").orElseThrow();
        assertThat(saved.getPasswordHash()).startsWith("$argon2id$");
        assertThat(passwordEncoder.matches("StrongPassword123", saved.getPasswordHash())).isTrue();

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"artem_kpi","password":"StrongPassword123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.access_token").isNotEmpty())
                .andExpect(jsonPath("$.token_type").value("Bearer"));

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"artem_kpi","password":"WrongPassword"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpoint_withoutToken_shouldReturn401() throws Exception {
        mockMvc.perform(get("/users"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("unauthorized"));
    }

    @Test
    void rbac_userRole_cannotAccessAdminEndpointsOrForeignData() throws Exception {
        String user1Resp = mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"user1","password":"Password123"}
                                """))
                .andReturn().getResponse().getContentAsString();
        Long user1Id = JsonPath.parse(user1Resp).read("$.id", Long.class);

        String user2Resp = mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"user2","password":"Password123"}
                                """))
                .andReturn().getResponse().getContentAsString();
        Long user2Id = JsonPath.parse(user2Resp).read("$.id", Long.class);

        String user1Token = loginAndGetToken("user1", "Password123");

        mockMvc.perform(post("/category/global")
                        .header("Authorization", "Bearer " + user1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Global Food"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("forbidden"));

        mockMvc.perform(get("/users")
                        .header("Authorization", "Bearer " + user1Token))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/user/" + user2Id)
                        .header("Authorization", "Bearer " + user1Token))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/user/" + user1Id)
                        .header("Authorization", "Bearer " + user1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("user1"));
    }

    @Test
    void rbac_auditorIsReadOnly_adminHasFullAccess_andFullExpenseFlowWorks() throws Exception {
        User admin = userRepository.save(User.builder()
                .name("Admin")
                .username("admin_test")
                .passwordHash(passwordEncoder.encode("AdminPass123"))
                .role(Role.ADMIN)
                .build());

        User auditor = userRepository.save(User.builder()
                .name("Auditor")
                .username("auditor_test")
                .passwordHash(passwordEncoder.encode("AuditorPass123"))
                .role(Role.AUDITOR)
                .build());

        String adminToken = loginAndGetToken(admin.getUsername(), "AdminPass123");
        String auditorToken = loginAndGetToken(auditor.getUsername(), "AuditorPass123");

        String catResp = mockMvc.perform(post("/category/global")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Transport"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long categoryId = JsonPath.parse(catResp).read("$.id", Long.class);

        String userResp = mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"spender","password":"UserPass123"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long userId = JsonPath.parse(userResp).read("$.id", Long.class);
        String userToken = loginAndGetToken("spender", "UserPass123");

        mockMvc.perform(post("/account")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"user_id":%d,"initial_balance":500.00}
                                """.formatted(userId)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/record")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"user_id":%d,"category_id":%d,"amount":150.00}
                                """.formatted(userId, categoryId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.remaining_balance").value(350.00));

        mockMvc.perform(get("/users")
                        .header("Authorization", "Bearer " + auditorToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/record")
                        .param("user_id", userId.toString())
                        .header("Authorization", "Bearer " + auditorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(post("/record")
                        .header("Authorization", "Bearer " + auditorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"user_id":%d,"category_id":%d,"amount":10.00}
                                """.formatted(userId, categoryId)))
                .andExpect(status().isForbidden());
    }

    private String loginAndGetToken(String username, String password) throws Exception {
        String body = mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","password":"%s"}
                                """.formatted(username, password)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.parse(body).read("$.access_token");
    }
}
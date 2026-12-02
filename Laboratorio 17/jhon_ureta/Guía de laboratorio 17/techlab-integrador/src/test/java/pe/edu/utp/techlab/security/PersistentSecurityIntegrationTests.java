 package pe.edu.utp.techlab.security;

 import static org.assertj.core.api.Assertions.assertThat;
 import static org.springframework.security.test.web.servlet.request.
   SecurityMockMvcRequestPostProcessors.csrf;
 import static org.springframework.security.test.web.servlet.request.
   SecurityMockMvcRequestPostProcessors.httpBasic;
 import static org.springframework.security.test.web.servlet.request.
   SecurityMockMvcRequestPostProcessors.user;
 import static org.springframework.security.test.web.servlet.response.

   SecurityMockMvcResultMatchers.authenticated;
 import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
 import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
 import static org.springframework.test.web.servlet.result.
   MockMvcResultMatchers.redirectedUrl;
 import static org.springframework.test.web.servlet.result.
   MockMvcResultMatchers.redirectedUrlPattern;
 import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

 import java.util.Set;
 import java.util.UUID;
 import org.junit.jupiter.api.BeforeEach;
 import org.junit.jupiter.api.Test;
 import org.springframework.beans.factory.annotation.Autowired;
 import org.springframework.boot.test.context.SpringBootTest;
 import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
 import org.springframework.mock.web.MockHttpSession;
 import org.springframework.security.crypto.password.PasswordEncoder;
 import org.springframework.test.context.ActiveProfiles;
 import org.springframework.test.context.TestPropertySource;
 import org.springframework.test.web.servlet.MockMvc;
 import org.springframework.test.web.servlet.MvcResult;
 import org.springframework.transaction.annotation.Transactional;
 import pe.edu.utp.techlab.security.model.UserAccount;
 import pe.edu.utp.techlab.security.repository.UserAccountRepository;

 @SpringBootTest
 @AutoConfigureMockMvc
 @ActiveProfiles("test")
 @TestPropertySource(properties = {
    "spring.datasource.url=${TECHLAB_TEST_DB_URL}"
 })
 @Transactional
 class PersistentSecurityIntegrationTests {
    private static final String PASSWORD = "Prueba-local-14!";
   @Autowired private MockMvc mvc;
   @Autowired private UserAccountRepository users;
   @Autowired private PasswordEncoder encoder;
   private String admin;
   private String student;

   @BeforeEach
   void prepare() {
     String suffix = UUID.randomUUID().toString().replace("-", "");
     admin = "admin_" + suffix;
     student = "student_" + suffix;
     users.save(new UserAccount(admin, encoder.encode(PASSWORD), true,
       Set.of("ROLE_USER", "ROLE_ADMIN")));
     users.save(new UserAccount(student, encoder.encode(PASSWORD), true,
       Set.of("ROLE_USER")));
     users.flush();
   }

   @Test
   void publicCatalogAndPrivateForm() throws Exception {
     mvc.perform(get("/cursos"))
       .andExpect(status().isOk());
     mvc.perform(get("/cursos/nuevo"))
       .andExpect(status().is3xxRedirection())

      .andExpect(redirectedUrlPattern("**/login"));
  }

  @Test
  void persistedAdminCanLogInAndOpenForm() throws Exception {
    MvcResult login = mvc.perform(post("/login").with(csrf())
        .param("username", admin).param("password", PASSWORD))
      .andExpect(redirectedUrl("/cursos"))
      .andExpect(authenticated().withUsername(admin))
      .andExpect(authenticated().withAuthentication(auth ->
        assertThat(auth.getAuthorities().stream()
          .map(a -> a.getAuthority()).toList())
          .contains("ROLE_ADMIN", "ROLE_USER")))
      .andReturn();
    MockHttpSession session =
      (MockHttpSession) login.getRequest().getSession(false);
    assertThat(session).isNotNull();
    mvc.perform(get("/cursos/nuevo").session(session))
      .andExpect(status().isOk());
  }

  @Test
  void persistedStudentCannotOpenAdminForm() throws Exception {
    MvcResult login = mvc.perform(post("/login").with(csrf())
        .param("username", student).param("password", PASSWORD))
      .andExpect(authenticated().withRoles("USER"))
      .andReturn();
    MockHttpSession session =
      (MockHttpSession) login.getRequest().getSession(false);
    assertThat(session).isNotNull();
    mvc.perform(get("/cursos/nuevo").session(session))
      .andExpect(status().isForbidden());
  }

  @Test
  void wrongPasswordAndDisabledAccountAreRejected() throws Exception {
    mvc.perform(post("/login").with(csrf())
         .param("username", admin).param("password", "incorrecta"))
      .andExpect(redirectedUrl("/login?error"));
    String disabled = "off_" + UUID.randomUUID().toString()
      .replace("-", "");
    users.saveAndFlush(new UserAccount(disabled,
      encoder.encode(PASSWORD), false, Set.of("ROLE_USER")));
    mvc.perform(post("/login").with(csrf())
         .param("username", disabled).param("password", PASSWORD))
      .andExpect(redirectedUrl("/login?error"));
  }

  @Test
  void webWritesRequireRoleAndCsrf() throws Exception {
    mvc.perform(post("/cursos").with(user(admin).roles("ADMIN")))
      .andExpect(status().isForbidden());
    mvc.perform(post("/cursos").with(user(student).roles("USER"))
        .with(csrf()))
      .andExpect(status().isForbidden());
    mvc.perform(post("/cursos").with(user(admin).roles("ADMIN"))
        .with(csrf()))
      .andExpect(status().isOk()); // formulario inválido, no crea datos
  }

  @Test
  void apiRequiresBearerAndAdminForWrites() throws Exception {
    String userJwt = tokens.issue(student, PASSWORD).access_token();
    String adminJwt = tokens.issue(admin, PASSWORD).access_token();
    mvc.perform(get("/api/v1/cursos")).andExpect(status().isUnauthorized());
    mvc.perform(get("/api/v1/cursos").header("Authorization", "Bearer " + userJwt)).andExpect(status().isOk());
    mvc.perform(post("/api/v1/cursos").header("Authorization", "Bearer " + adminJwt)
      .contentType(org.springframework.http.MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isBadRequest());
  }
  @Autowired pe.edu.utp.techlab.security.service.TokenService tokens;
 @Autowired org.springframework.jdbc.core.JdbcTemplate jdbc;
 @Test void migrationV4Applied() {
   assertThat(jdbc.queryForList("SELECT version FROM flyway_schema_history WHERE success = true", String.class)).contains("1", "2", "3", "4", "5");
 }
 @Test void profileRoles() throws Exception {
   mvc.perform(get("/perfil")).andExpect(status().is3xxRedirection());
   mvc.perform(get("/perfil").with(user(student).roles("USER"))).andExpect(status().isOk());
   mvc.perform(get("/perfil").with(user(admin).roles("ADMIN"))).andExpect(status().isOk());
 }
}

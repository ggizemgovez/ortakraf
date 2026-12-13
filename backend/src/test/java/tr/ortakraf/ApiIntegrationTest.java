package tr.ortakraf;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

import tr.ortakraf.branch.BranchRepository;
import tr.ortakraf.employee.Employee;
import tr.ortakraf.employee.EmployeeRepository;
import tr.ortakraf.member.MemberRepository;

/**
 * End-to-end tests of the Sprint 1 API through HTTP, with security and the H2 test database:
 * registration (US-08), login (US-09, US-10), role-based access (T-10.2) and the catalogue (US-01 – US-04).
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {

	@Autowired
	MockMvc mvc;
	@Autowired
	MemberRepository members;
	@Autowired
	EmployeeRepository employees;
	@Autowired
	BranchRepository branches;
	@Autowired
	PasswordEncoder passwordEncoder;

	@BeforeEach
	void cleanUsers() {
		members.deleteAll();
		employees.deleteAll();
	}

	private String register(String email) throws Exception {
		return """
				{"fullName":"Ayşe Demir","phoneNumber":"+90 532 000 00 00","email":"%s",
				 "password":"borrow-a-drill","homeBranchId":1}""".formatted(email);
	}

	private String loginToken(String email, String password) throws Exception {
		String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, password)))
			.andExpect(status().isOk())
			.andReturn().getResponse().getContentAsString();
		return JsonPath.read(body, "$.token");
	}

	private String memberToken() throws Exception {
		mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(register("ayse@example.com")))
			.andExpect(status().isCreated());
		return loginToken("ayse@example.com", "borrow-a-drill");
	}

	private String employeeToken() throws Exception {
		employees.save(new Employee("Mehmet Yılmaz", "mehmet@ortakraf.local", passwordEncoder.encode("desk-pass-1"),
				"Tuesday", branches.findById(1L).orElseThrow()));
		return loginToken("mehmet@ortakraf.local", "desk-pass-1");
	}

	@Test
	@DisplayName("the branch list for the registration form is public")
	void branchesArePublic() throws Exception {
		mvc.perform(get("/api/branches"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()", is(2)));
	}

	@Test
	@DisplayName("US-08: registration answers 201 with trust score 50 and identityVerified = false")
	void registration() throws Exception {
		mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(register("ayse@example.com")))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.trustScore", is(50)))
			.andExpect(jsonPath("$.identityVerified", is(false)))
			.andExpect(jsonPath("$.homeBranchName", is("Zafer Mahallesi Muhtarlığı")));
	}

	@Test
	@DisplayName("US-08: a second registration with the same e-mail answers 409")
	void duplicateRegistration() throws Exception {
		mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(register("ayse@example.com")))
			.andExpect(status().isCreated());
		mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(register("AYSE@example.com")))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.detail", is("This e-mail is already registered")));
	}

	@Test
	@DisplayName("US-08: invalid fields answer 400 with the field names")
	void invalidRegistration() throws Exception {
		mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
				.content("{\"fullName\":\"\",\"phoneNumber\":\"abc\",\"email\":\"not-an-email\",\"password\":\"short\",\"homeBranchId\":1}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.fields.email").exists())
			.andExpect(jsonPath("$.fields.password").exists());
	}

	@Test
	@DisplayName("US-09: a wrong password answers 401 \"Invalid e-mail or password\"")
	void wrongPassword() throws Exception {
		memberToken();
		mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"ayse@example.com\",\"password\":\"wrong-password\"}"))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.detail", is("Invalid e-mail or password")));
	}

	@Test
	@DisplayName("the catalogue needs a login token (401 without one)")
	void catalogueNeedsLogin() throws Exception {
		mvc.perform(get("/api/items")).andExpect(status().isUnauthorized());
	}

	@Test
	@DisplayName("US-09 + US-01: after login the member sees the items of the home branch")
	void memberSeesHomeBranchCatalogue() throws Exception {
		String token = memberToken();
		mvc.perform(get("/api/items").header("Authorization", "Bearer " + token))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.totalElements", is(12)))
			.andExpect(jsonPath("$.content[*].branch.id", everyItem(is(1))))
			.andExpect(jsonPath("$.content[*].name", hasItem("Bosch Drill")));
	}

	@Test
	@DisplayName("US-02 + US-03: category filter and search through the API")
	void filterAndSearch() throws Exception {
		String token = memberToken();
		mvc.perform(get("/api/items").param("categoryId", "1").header("Authorization", "Bearer " + token))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.content[*].category.name", everyItem(is("Tools"))));
		mvc.perform(get("/api/items").param("q", "DRILL").header("Authorization", "Bearer " + token))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.content[0].name", is("Bosch Drill")))
			.andExpect(jsonPath("$.content.length()", is(1)));
	}

	@Test
	@DisplayName("US-04: an unknown item id answers 404")
	void unknownItem() throws Exception {
		String token = memberToken();
		mvc.perform(get("/api/items/999999").header("Authorization", "Bearer " + token))
			.andExpect(status().isNotFound());
	}

	@Test
	@DisplayName("US-10: an employee sees the desk menu (checkout, return)")
	void employeeDesk() throws Exception {
		String token = employeeToken();
		mvc.perform(get("/api/desk/menu").header("Authorization", "Bearer " + token))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.actions[*].id", hasItem("checkout")))
			.andExpect(jsonPath("$.actions[*].id", hasItem("return")));
	}

	@Test
	@DisplayName("US-10: a member account opening a desk page gets 403")
	void memberCannotOpenDesk() throws Exception {
		String token = memberToken();
		mvc.perform(get("/api/desk/menu").header("Authorization", "Bearer " + token))
			.andExpect(status().isForbidden());
	}
}

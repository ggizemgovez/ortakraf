package tr.ortakraf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.jayway.jsonpath.JsonPath;

import tr.ortakraf.branch.BranchRepository;
import tr.ortakraf.employee.Employee;
import tr.ortakraf.employee.EmployeeRepository;
import tr.ortakraf.member.Member;
import tr.ortakraf.member.MemberRepository;

/** End-to-end tests of the borrowing cycle (Sprint 2) through HTTP, with security and the H2 test database. */
@SpringBootTest
@AutoConfigureMockMvc
class BorrowingIntegrationTest {

	private static final String PASSWORD = "borrow-a-drill";

	@Autowired
	MockMvc mvc;
	@Autowired
	MemberRepository members;
	@Autowired
	EmployeeRepository employees;
	@Autowired
	BranchRepository branches;
	@Autowired
	PasswordEncoder encoder;
	@Autowired
	JdbcTemplate jdbc;

	private final LocalDate today = LocalDate.now(java.time.ZoneId.of("Europe/Istanbul"));
	private String ayse;
	private String fatma;
	private String mehmet;
	private int drill;

	@BeforeEach
	void setUp() throws Exception {
		clean();
		var branch = branches.findById(1L).orElseThrow();
		String hash = encoder.encode(PASSWORD);
		members.save(new Member("Ayşe Demir", "+90 532 000 00 00", "ayse@example.com", hash, branch));
		members.save(new Member("Fatma Kaya", "+90 532 000 00 01", "fatma@example.com", hash, branch));
		employees.save(new Employee("Mehmet Yılmaz", "mehmet@ortakraf.local", hash, "Tuesday", branch));
		ayse = token("ayse@example.com");
		fatma = token("fatma@example.com");
		mehmet = token("mehmet@ortakraf.local");
		drill = jdbc.queryForObject("select id from item where name = 'Bosch Drill'", Integer.class);
	}

	@AfterEach
	void clean() {
		jdbc.update("delete from reservation");
		members.deleteAll();
		employees.deleteAll();
	}

	private String token(String email) throws Exception {
		String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, PASSWORD)))
			.andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
		return JsonPath.read(body, "$.token");
	}

	private ResultActions send(MockHttpServletRequestBuilder request, String token) throws Exception {
		return mvc.perform(request.header("Authorization", "Bearer " + token));
	}

	private ResultActions reserve(String token, LocalDate from, LocalDate to) throws Exception {
		return send(post("/api/reservations").contentType(MediaType.APPLICATION_JSON)
			.content("{\"itemId\":%d,\"startDate\":\"%s\",\"endDate\":\"%s\"}".formatted(drill, from, to)), token);
	}

	@Test
	@DisplayName("US-13: reserving answers 201 PENDING, an overlap 409 and an end before the start 400")
	void reserving() throws Exception {
		reserve(ayse, today, today.plusDays(2)).andExpect(status().isCreated())
			.andExpect(jsonPath("$.status", is("PENDING")))
			.andExpect(jsonPath("$.itemName", is("Bosch Drill")));
		reserve(fatma, today.plusDays(1), today.plusDays(4)).andExpect(status().isConflict())
			.andExpect(jsonPath("$.detail", is("This item is already reserved for these dates")));
		reserve(fatma, today.plusDays(9), today.plusDays(8)).andExpect(status().isBadRequest());
	}

	@Test
	@DisplayName("US-13: a missing date answers 400 with the field name")
	void missingDate() throws Exception {
		send(post("/api/reservations").contentType(MediaType.APPLICATION_JSON)
			.content("{\"itemId\":%d,\"startDate\":\"%s\"}".formatted(drill, today)), ayse)
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.fields.endDate").exists());
	}

	@Test
	@DisplayName("US-13: only members can reserve (401 without a login, 403 for an employee)")
	void onlyMembersReserve() throws Exception {
		mvc.perform(post("/api/reservations")).andExpect(status().isUnauthorized());
		reserve(mehmet, today, today).andExpect(status().isForbidden());
	}

	@Test
	@DisplayName("US-13: two members who reserve the same dates at the same moment cannot both succeed")
	void simultaneousReservations() throws Exception {
		try (var pool = Executors.newFixedThreadPool(2)) {
			List<Callable<Integer>> calls = List.of(
					() -> reserve(ayse, today, today.plusDays(1)).andReturn().getResponse().getStatus(),
					() -> reserve(fatma, today, today.plusDays(1)).andReturn().getResponse().getStatus());
			var results = pool.invokeAll(calls);
			assertThat(List.of(results.get(0).get(), results.get(1).get())).containsExactlyInAnyOrder(201, 409);
		}
	}

	@Test
	@DisplayName("US-14: list and cancel through the API; another member gets 404")
	void listAndCancel() throws Exception {
		int id = JsonPath.read(reserve(ayse, today, today.plusDays(2)).andReturn().getResponse().getContentAsString(), "$.id");

		send(get("/api/reservations"), ayse).andExpect(status().isOk())
			.andExpect(jsonPath("$.length()", is(1)))
			.andExpect(jsonPath("$[0].branchName", is("Zafer Mahallesi Muhtarlığı")));
		send(get("/api/reservations"), fatma).andExpect(jsonPath("$.length()", is(0)));
		send(post("/api/reservations/" + id + "/cancel"), fatma).andExpect(status().isNotFound());
		send(post("/api/reservations/" + id + "/cancel"), ayse).andExpect(status().isOk())
			.andExpect(jsonPath("$.status", is("CANCELLED")));
		send(post("/api/reservations/" + id + "/cancel"), ayse).andExpect(status().isConflict());
	}
}

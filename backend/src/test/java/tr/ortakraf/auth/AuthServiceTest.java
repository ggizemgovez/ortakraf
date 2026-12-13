package tr.ortakraf.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import tr.ortakraf.auth.AuthDtos.LoginRequest;
import tr.ortakraf.auth.AuthDtos.RegisterRequest;
import tr.ortakraf.branch.Branch;
import tr.ortakraf.branch.BranchRepository;
import tr.ortakraf.branch.Municipality;
import tr.ortakraf.common.ApiErrors;
import tr.ortakraf.employee.Employee;
import tr.ortakraf.employee.EmployeeRepository;
import tr.ortakraf.member.Member;
import tr.ortakraf.member.MemberRepository;
import tr.ortakraf.security.Role;
import tr.ortakraf.security.TokenService;

/** T-08.3 and T-09.3: unit tests of registration and login with mocked repositories. */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

	@Mock
	MemberRepository members;
	@Mock
	EmployeeRepository employees;
	@Mock
	BranchRepository branches;
	@Mock
	TokenService tokens;

	PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);
	AuthService auth;
	Branch zafer;

	@BeforeEach
	void setUp() {
		auth = new AuthService(members, employees, branches, passwordEncoder, tokens);
		zafer = new Branch("Zafer Mahallesi Muhtarlığı", "Zafer Mah.", "Efeler", "Tue, Sat",
				new Municipality("Efeler Belediyesi", "Aydın"));
		ReflectionTestUtils.setField(zafer, "id", 1L);
	}

	private static RegisterRequest ayse() {
		return new RegisterRequest("Ayşe Demir", "+90 532 000 00 00", "Ayse@Example.com", "borrow-a-drill", 1L);
	}

	@Test
	@DisplayName("US-08: valid data creates a member with trust score 50 and identityVerified = false")
	void registerCreatesMemberWithDefaults() {
		when(members.existsByEmailIgnoreCase("ayse@example.com")).thenReturn(false);
		when(branches.findById(1L)).thenReturn(Optional.of(zafer));
		when(members.save(any(Member.class))).thenAnswer(inv -> inv.getArgument(0));

		var response = auth.register(ayse());

		assertThat(response.trustScore()).isEqualTo(50);
		assertThat(response.identityVerified()).isFalse();
		assertThat(response.email()).isEqualTo("ayse@example.com");
		assertThat(response.homeBranchName()).isEqualTo("Zafer Mahallesi Muhtarlığı");
	}

	@Test
	@DisplayName("US-08: the password is stored as a BCrypt hash, never as plain text")
	void registerHashesPassword() {
		when(members.existsByEmailIgnoreCase(anyString())).thenReturn(false);
		when(branches.findById(1L)).thenReturn(Optional.of(zafer));
		when(members.save(any(Member.class))).thenAnswer(inv -> inv.getArgument(0));

		auth.register(ayse());

		ArgumentCaptor<Member> saved = ArgumentCaptor.forClass(Member.class);
		verify(members).save(saved.capture());
		assertThat(saved.getValue().getPasswordHash()).isNotEqualTo("borrow-a-drill").startsWith("$2");
		assertThat(passwordEncoder.matches("borrow-a-drill", saved.getValue().getPasswordHash())).isTrue();
	}

	@Test
	@DisplayName("US-08: an e-mail that is already used is rejected")
	void registerRejectsDuplicateEmail() {
		when(members.existsByEmailIgnoreCase("ayse@example.com")).thenReturn(true);

		assertThatThrownBy(() -> auth.register(ayse())).isInstanceOf(ApiErrors.Conflict.class);
		verify(members, never()).save(any());
	}

	@Test
	@DisplayName("US-08: an unknown home branch is rejected")
	void registerRejectsUnknownBranch() {
		when(members.existsByEmailIgnoreCase(anyString())).thenReturn(false);
		when(branches.findById(1L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> auth.register(ayse())).isInstanceOf(ApiErrors.BadRequest.class);
	}

	@Test
	@DisplayName("US-09: correct credentials give a MEMBER token")
	void memberLogin() {
		Member member = new Member("Ayşe Demir", "+90", "ayse@example.com", passwordEncoder.encode("borrow-a-drill"),
				zafer);
		ReflectionTestUtils.setField(member, "id", 7L);
		when(members.findByEmailIgnoreCase("ayse@example.com")).thenReturn(Optional.of(member));
		when(tokens.issue(Role.MEMBER, 7L, "ayse@example.com", "Ayşe Demir", 1L)).thenReturn("signed-token");

		var response = auth.login(new LoginRequest(" AYSE@example.com ", "borrow-a-drill"));

		assertThat(response.token()).isEqualTo("signed-token");
		assertThat(response.role()).isEqualTo(Role.MEMBER);
		assertThat(response.branchName()).isEqualTo("Zafer Mahallesi Muhtarlığı");
	}

	@Test
	@DisplayName("US-09: a wrong password gives \"Invalid e-mail or password\"")
	void wrongPassword() {
		Member member = new Member("Ayşe Demir", "+90", "ayse@example.com", passwordEncoder.encode("borrow-a-drill"),
				zafer);
		when(members.findByEmailIgnoreCase("ayse@example.com")).thenReturn(Optional.of(member));
		when(employees.findByEmailIgnoreCase("ayse@example.com")).thenReturn(Optional.empty());

		assertThatThrownBy(() -> auth.login(new LoginRequest("ayse@example.com", "wrong-password")))
			.isInstanceOf(ApiErrors.InvalidCredentials.class)
			.hasMessage("Invalid e-mail or password");
		verify(tokens, never()).issue(any(), anyLong(), anyString(), anyString(), anyLong());
	}

	@Test
	@DisplayName("US-09: an unknown e-mail gives the same answer as a wrong password")
	void unknownEmail() {
		when(members.findByEmailIgnoreCase(anyString())).thenReturn(Optional.empty());
		when(employees.findByEmailIgnoreCase(anyString())).thenReturn(Optional.empty());

		assertThatThrownBy(() -> auth.login(new LoginRequest("nobody@example.com", "whatever1")))
			.isInstanceOf(ApiErrors.InvalidCredentials.class)
			.hasMessage("Invalid e-mail or password");
	}

	@Test
	@DisplayName("US-10: an employee account logs in with the EMPLOYEE role")
	void employeeLogin() {
		Employee mehmet = new Employee("Mehmet Yılmaz", "mehmet@ortakraf.local", passwordEncoder.encode("desk-pass-1"),
				"Tuesday", zafer);
		ReflectionTestUtils.setField(mehmet, "id", 3L);
		when(members.findByEmailIgnoreCase("mehmet@ortakraf.local")).thenReturn(Optional.empty());
		when(employees.findByEmailIgnoreCase("mehmet@ortakraf.local")).thenReturn(Optional.of(mehmet));
		when(tokens.issue(eq(Role.EMPLOYEE), eq(3L), anyString(), anyString(), eq(1L))).thenReturn("desk-token");

		var response = auth.login(new LoginRequest("mehmet@ortakraf.local", "desk-pass-1"));

		assertThat(response.role()).isEqualTo(Role.EMPLOYEE);
		assertThat(response.token()).isEqualTo("desk-token");
	}
}

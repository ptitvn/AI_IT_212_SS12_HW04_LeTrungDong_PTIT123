package com.ptit.studenthub.service;

import com.ptit.studenthub.model.Customer;
import com.ptit.studenthub.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    private CustomerRegisterDTO validDTO;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @BeforeEach
    void setUp() {
        validDTO = new CustomerRegisterDTO();
        validDTO.setFullName("Lê Trung Đông");
        validDTO.setEmail("dong.lt@gmail.com");
        validDTO.setPhone("0912345678");
        validDTO.setCitizenId("001204001234");
    }

    // Helper method to assert validation constraint violations
    private void assertViolation(CustomerRegisterDTO dto, String expectedMessage) {
        Set<ConstraintViolation<CustomerRegisterDTO>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty(), "Expected validation violations, but none found.");
        boolean messageFound = violations.stream()
                .anyMatch(v -> v.getMessage().equals(expectedMessage));
        assertTrue(messageFound, "Expected error message: '" + expectedMessage + "', but got: " + 
                violations.stream().map(ConstraintViolation::getMessage).collect(Collectors.joining(", ")));
    }

    // Helper method to assert NO validation violations
    private void assertNoViolations(CustomerRegisterDTO dto) {
        Set<ConstraintViolation<CustomerRegisterDTO>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty(), "Expected no validation violations, but found: " + 
                violations.stream().map(ConstraintViolation::getMessage).collect(Collectors.joining(", ")));
    }

    // ==========================================
    // POSITIVE TEST CASES
    // ==========================================

    @Test
    @DisplayName("TC-01: Đăng ký khách hàng thành công khi tất cả dữ liệu hợp lệ")
    void registerCustomer_Success() {
        // Given
        assertNoViolations(validDTO);
        when(customerRepository.existsByEmail(validDTO.getEmail())).thenReturn(false);
        when(customerRepository.existsByPhone(validDTO.getPhone())).thenReturn(false);
        when(customerRepository.existsByCitizenId(validDTO.getCitizenId())).thenReturn(false);

        Customer savedCustomer = new Customer();
        savedCustomer.setId(1L);
        savedCustomer.setFullName(validDTO.getFullName());
        savedCustomer.setEmail(validDTO.getEmail());
        savedCustomer.setPhone(validDTO.getPhone());
        savedCustomer.setCitizenId(validDTO.getCitizenId());
        
        when(customerRepository.save(any(Customer.class))).thenReturn(savedCustomer);

        // When
        Customer result = customerService.registerCustomer(validDTO);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Lê Trung Đông", result.getFullName());
        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    // ==========================================
    // NEGATIVE & BOUNDARY TEST CASES: FULL NAME
    // ==========================================

    @Test
    @DisplayName("TC-02: Lỗi validation khi Họ và tên để trống hoặc chỉ có khoảng trắng")
    void validate_FullName_Blank() {
        validDTO.setFullName("");
        assertViolation(validDTO, "Họ và tên không được để trống");

        validDTO.setFullName("   ");
        assertViolation(validDTO, "Họ và tên không được để trống");
    }

    @Test
    @DisplayName("TC-03: Lỗi validation khi Họ và tên quá ngắn (1 ký tự)")
    void validate_FullName_TooShort() {
        validDTO.setFullName("N");
        assertViolation(validDTO, "Họ và tên phải từ 2 đến 50 ký tự");
    }

    @Test
    @DisplayName("TC-04: Lỗi validation khi Họ và tên quá dài (vượt quá 50 ký tự)")
    void validate_FullName_TooLong() {
        String longName = "Nguyễn Hoàng Phan Anh Thư Vương Trần Lê Ngô Huỳnh Bùi Phước"; // 51 ký tự
        validDTO.setFullName(longName);
        assertViolation(validDTO, "Họ và tên phải từ 2 đến 50 ký tự");
    }

    @Test
    @DisplayName("TC-05: Lỗi validation khi Họ và tên chứa số hoặc ký tự đặc biệt")
    void validate_FullName_ContainsInvalidChars() {
        validDTO.setFullName("Nguyễn Văn A123");
        assertViolation(validDTO, "Họ và tên không được chứa số hoặc ký tự đặc biệt");

        validDTO.setFullName("Trần @ Hùng");
        assertViolation(validDTO, "Họ và tên không được chứa số hoặc ký tự đặc biệt");
    }

    // ==========================================
    // NEGATIVE & BOUNDARY TEST CASES: EMAIL
    // ==========================================

    @Test
    @DisplayName("TC-06: Lỗi validation khi Email để trống")
    void validate_Email_Blank() {
        validDTO.setEmail("");
        assertViolation(validDTO, "Email không được để trống");
    }

    @Test
    @DisplayName("TC-07: Lỗi validation khi Email không đúng định dạng")
    void validate_Email_InvalidFormat() {
        validDTO.setEmail("dong.lt.gmail.com");
        assertViolation(validDTO, "Email không đúng định dạng");

        validDTO.setEmail("dong@gmail");
        assertViolation(validDTO, "Email không đúng định dạng");
    }

    @Test
    @DisplayName("TC-08: Thất bại khi đăng ký với Email trùng lặp")
    void registerCustomer_ThrowsException_WhenEmailExists() {
        // Given
        when(customerRepository.existsByEmail(validDTO.getEmail())).thenReturn(true);

        // When & Then
        DuplicateResourceException exception = assertThrows(DuplicateResourceException.class, () -> {
            customerService.registerCustomer(validDTO);
        });

        assertEquals("Email đã được đăng ký", exception.getMessage());
        verify(customerRepository, never()).save(any(Customer.class));
    }

    // ==========================================
    // NEGATIVE & BOUNDARY TEST CASES: PHONE
    // ==========================================

    @Test
    @DisplayName("TC-09: Lỗi validation khi Số điện thoại để trống")
    void validate_Phone_Blank() {
        validDTO.setPhone("");
        assertViolation(validDTO, "Số điện thoại không được để trống");
    }

    @Test
    @DisplayName("TC-10: Lỗi validation khi Số điện thoại không đủ hoặc vượt quá 10 chữ số")
    void validate_Phone_InvalidLength() {
        validDTO.setPhone("091234567"); // 9 số
        assertViolation(validDTO, "Số điện thoại không đúng định dạng đầu số nhà mạng VN");

        validDTO.setPhone("09123456789"); // 11 số
        assertViolation(validDTO, "Số điện thoại không đúng định dạng đầu số nhà mạng VN");
    }

    @Test
    @DisplayName("TC-11: Lỗi validation khi Số điện thoại sai đầu số nhà mạng VN")
    void validate_Phone_InvalidPrefix() {
        validDTO.setPhone("0123456789"); // Đầu 01 không thuộc các đầu số quy định (03, 05, 07, 08, 09)
        assertViolation(validDTO, "Số điện thoại không đúng định dạng đầu số nhà mạng VN");

        validDTO.setPhone("0243123456");
        assertViolation(validDTO, "Số điện thoại không đúng định dạng đầu số nhà mạng VN");
    }

    @Test
    @DisplayName("TC-12: Thất bại khi đăng ký với Số điện thoại trùng lặp")
    void registerCustomer_ThrowsException_WhenPhoneExists() {
        // Given
        when(customerRepository.existsByEmail(validDTO.getEmail())).thenReturn(false);
        when(customerRepository.existsByPhone(validDTO.getPhone())).thenReturn(true);

        // When & Then
        DuplicateResourceException exception = assertThrows(DuplicateResourceException.class, () -> {
            customerService.registerCustomer(validDTO);
        });

        assertEquals("Số điện thoại đã được đăng ký", exception.getMessage());
        verify(customerRepository, never()).save(any(Customer.class));
    }

    // ==========================================
    // NEGATIVE & BOUNDARY TEST CASES: CITIZEN ID
    // ==========================================

    @Test
    @DisplayName("TC-13: Lỗi validation khi Số CCCD để trống")
    void validate_CitizenId_Blank() {
        validDTO.setCitizenId("");
        assertViolation(validDTO, "Số CCCD không được để trống");
    }

    @Test
    @DisplayName("TC-14: Lỗi validation khi Số CCCD không đúng 12 chữ số")
    void validate_CitizenId_InvalidLength() {
        validDTO.setCitizenId("00120400123"); // 11 số
        assertViolation(validDTO, "Số CCCD phải bao gồm đúng 12 chữ số");

        validDTO.setCitizenId("0012040012345"); // 13 số
        assertViolation(validDTO, "Số CCCD phải bao gồm đúng 12 chữ số");
    }

    @Test
    @DisplayName("TC-15: Lỗi validation khi Số CCCD chứa chữ cái hoặc ký tự đặc biệt")
    void validate_CitizenId_ContainsLetters() {
        validDTO.setCitizenId("00120400123A");
        assertViolation(validDTO, "Số CCCD phải bao gồm đúng 12 chữ số");
    }

    @Test
    @DisplayName("TC-16: Thất bại khi đăng ký với Số CCCD trùng lặp")
    void registerCustomer_ThrowsException_WhenCitizenIdExists() {
        // Given
        when(customerRepository.existsByEmail(validDTO.getEmail())).thenReturn(false);
        when(customerRepository.existsByPhone(validDTO.getPhone())).thenReturn(false);
        when(customerRepository.existsByCitizenId(validDTO.getCitizenId())).thenReturn(true);

        // When & Then
        DuplicateResourceException exception = assertThrows(DuplicateResourceException.class, () -> {
            customerService.registerCustomer(validDTO);
        });

        assertEquals("Số CCCD đã tồn tại", exception.getMessage());
        verify(customerRepository, never()).save(any(Customer.class));
    }
}
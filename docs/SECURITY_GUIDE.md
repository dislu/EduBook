# EduBook Security Guide

## Table of Contents
1. [Security Overview](#security-overview)
2. [Authentication & Authorization](#authentication--authorization)
3. [Data Protection](#data-protection)
4. [Input Validation & Sanitization](#input-validation--sanitization)
5. [Session Management](#session-management)
6. [API Security](#api-security)
7. [Database Security](#database-security)
8. [Frontend Security](#frontend-security)
9. [Infrastructure Security](#infrastructure-security)
10. [Security Monitoring](#security-monitoring)
11. [Incident Response](#incident-response)
12. [Compliance & Standards](#compliance--standards)

---

## Security Overview

EduBook implements a comprehensive security framework following industry best practices and security standards. The system employs defense-in-depth strategies to protect user data, educational content, and system integrity.

### Security Architecture Principles

1. **Zero Trust Architecture**: Never trust, always verify
2. **Defense in Depth**: Multiple layers of security controls
3. **Principle of Least Privilege**: Minimal access rights for users and processes
4. **Secure by Default**: Secure configurations out of the box
5. **Privacy by Design**: Data protection integrated into system design
6. **Regular Security Updates**: Continuous security patching and updates

### Security Threat Model

#### Identified Threats
- **Authentication Bypass**: Unauthorized access attempts
- **Data Breaches**: Exposure of sensitive user information
- **Injection Attacks**: SQL injection, XSS, CSRF attacks
- **Privilege Escalation**: Users accessing resources beyond their role
- **Session Hijacking**: Unauthorized session takeover
- **DDoS Attacks**: System availability threats
- **Malicious File Uploads**: Code injection through file uploads
- **API Abuse**: Automated attacks on API endpoints

#### Risk Assessment Matrix

| Threat Category | Probability | Impact | Risk Level | Mitigation |
|----------------|-------------|---------|------------|------------|
| Authentication Bypass | Medium | High | High | JWT, MFA, Rate limiting |
| Data Breach | Low | Critical | High | Encryption, Access controls |
| SQL Injection | Low | High | Medium | Parameterized queries, ORM |
| XSS Attacks | Medium | Medium | Medium | Input sanitization, CSP |
| Session Hijacking | Low | High | Medium | HTTPS, Secure cookies |
| DDoS Attacks | High | Medium | Medium | Load balancing, Rate limiting |

---

## Authentication & Authorization

### JWT-Based Authentication

#### JWT Token Structure
```json
{
  "header": {
    "alg": "HS256",
    "typ": "JWT"
  },
  "payload": {
    "sub": "user@example.com",
    "userId": 123,
    "role": "STUDENT",
    "exp": 1640995200,
    "iat": 1640908800,
    "jti": "unique-token-id"
  },
  "signature": "HMACSHA256(...)"
}
```

#### JWT Security Implementation
```java
@Component
public class JwtTokenProvider {
    
    @Value("${jwt.secret}")
    private String jwtSecret;
    
    @Value("${jwt.expiration}")
    private int jwtExpiration;
    
    private final Algorithm algorithm;
    
    @PostConstruct
    public void init() {
        this.algorithm = Algorithm.HMAC256(jwtSecret.getBytes());
    }
    
    public String generateToken(UserPrincipal userPrincipal) {
        Date expiryDate = new Date(System.currentTimeMillis() + jwtExpiration);
        
        return JWT.create()
            .withSubject(userPrincipal.getEmail())
            .withClaim("userId", userPrincipal.getId())
            .withClaim("role", userPrincipal.getRole().name())
            .withIssuedAt(new Date())
            .withExpiresAt(expiryDate)
            .withJWTId(UUID.randomUUID().toString())
            .sign(algorithm);
    }
    
    public boolean validateToken(String token) {
        try {
            JWTVerifier verifier = JWT.require(algorithm)
                .build();
            verifier.verify(token);
            return true;
        } catch (JWTVerificationException exception) {
            logger.error("Invalid JWT token: {}", exception.getMessage());
            return false;
        }
    }
    
    public Claims getClaimsFromToken(String token) {
        JWTVerifier verifier = JWT.require(algorithm).build();
        DecodedJWT decodedJWT = verifier.verify(token);
        
        Claims claims = new Claims();
        claims.setSubject(decodedJWT.getSubject());
        claims.setUserId(decodedJWT.getClaim("userId").asLong());
        claims.setRole(decodedJWT.getClaim("role").asString());
        claims.setExpiration(decodedJWT.getExpiresAt());
        
        return claims;
    }
}
```

### Role-Based Access Control (RBAC)

#### Security Configuration
```java
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(
    securedEnabled = true,
    jsr250Enabled = true,
    prePostEnabled = true
)
public class SecurityConfig {
    
    @Autowired
    private JwtAuthenticationEntryPoint unauthorizedHandler;
    
    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12); // Strong encryption strength
    }
    
    @Bean
    public AuthenticationManager authenticationManager(
        AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
    
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http.cors()
            .and()
            .csrf().disable()
            .exceptionHandling()
                .authenticationEntryPoint(unauthorizedHandler)
            .and()
            .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            .authorizeRequests()
                // Public endpoints
                .antMatchers("/api/auth/**").permitAll()
                .antMatchers("/api/public/**").permitAll()
                .antMatchers("/actuator/health").permitAll()
                
                // Student endpoints
                .antMatchers(HttpMethod.GET, "/api/courses/**").hasAnyRole("STUDENT", "INSTRUCTOR", "ADMIN")
                .antMatchers(HttpMethod.POST, "/api/enrollments").hasRole("STUDENT")
                .antMatchers(HttpMethod.POST, "/api/test-results").hasRole("STUDENT")
                
                // Instructor endpoints
                .antMatchers(HttpMethod.POST, "/api/courses").hasAnyRole("INSTRUCTOR", "ADMIN")
                .antMatchers(HttpMethod.PUT, "/api/courses/**").hasAnyRole("INSTRUCTOR", "ADMIN")
                .antMatchers(HttpMethod.POST, "/api/tests").hasAnyRole("INSTRUCTOR", "ADMIN")
                
                // Admin endpoints
                .antMatchers("/api/admin/**").hasRole("ADMIN")
                .antMatchers(HttpMethod.DELETE, "/api/users/**").hasRole("ADMIN")
                
                // All other requests need authentication
                .anyRequest().authenticated()
            .and()
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
            
        // Security headers
        http.headers()
            .frameOptions().deny()
            .contentTypeOptions().and()
            .httpStrictTransportSecurity(hstsConfig -> hstsConfig
                .maxAgeInSeconds(31536000)
                .includeSubdomains(true))
            .and()
            .headers().cacheControl();
    }
}
```

#### Method-Level Security
```java
@RestController
@RequestMapping("/api/courses")
public class CourseController {
    
    @PreAuthorize("hasRole('ADMIN') or (hasRole('INSTRUCTOR') and @courseService.isOwner(#id, authentication.name))")
    @PutMapping("/{id}")
    public ResponseEntity<CourseDto> updateCourse(
        @PathVariable Long id, 
        @RequestBody @Valid UpdateCourseRequest request) {
        return ResponseEntity.ok(courseService.updateCourse(id, request));
    }
    
    @PreAuthorize("@testService.canAccessTest(#testId, authentication.name)")
    @PostMapping("/tests/{testId}/submit")
    public ResponseEntity<TestResultDto> submitTest(
        @PathVariable Long testId,
        @RequestBody @Valid TestSubmissionRequest request) {
        return ResponseEntity.ok(testService.submitTest(testId, request));
    }
}

@Service
public class CourseService {
    
    public boolean isOwner(Long courseId, String userEmail) {
        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new CourseNotFoundException(courseId));
        
        User instructor = userRepository.findByEmail(userEmail)
            .orElseThrow(() -> new UserNotFoundException(userEmail));
        
        return course.getInstructor().getId().equals(instructor.getId());
    }
}
```

### Multi-Factor Authentication (MFA)

#### TOTP Implementation
```java
@Service
public class MfaService {
    
    private final TOTPGenerator totpGenerator;
    private final QRCodeGenerator qrCodeGenerator;
    
    public MfaSetupDto setupMfa(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new UserNotFoundException(userId));
        
        // Generate secret key
        String secretKey = generateSecretKey();
        user.setMfaSecret(encryptSecret(secretKey));
        user.setMfaEnabled(false); // Enabled after verification
        userRepository.save(user);
        
        // Generate QR code
        String qrCodeUrl = totpGenerator.getGoogleAuthenticatorBarCode(
            user.getEmail(), 
            "EduBook", 
            secretKey
        );
        
        byte[] qrCodeImage = qrCodeGenerator.generateQRCode(qrCodeUrl);
        
        return MfaSetupDto.builder()
            .secretKey(secretKey)
            .qrCodeImage(Base64.getEncoder().encodeToString(qrCodeImage))
            .backupCodes(generateBackupCodes(userId))
            .build();
    }
    
    public boolean verifyMfaToken(Long userId, String token) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new UserNotFoundException(userId));
        
        if (!user.isMfaEnabled()) {
            return false;
        }
        
        String secretKey = decryptSecret(user.getMfaSecret());
        String serverToken = totpGenerator.generate(secretKey);
        
        // Allow for time skew (±30 seconds)
        return token.equals(serverToken) || 
               token.equals(totpGenerator.generate(secretKey, -1)) ||
               token.equals(totpGenerator.generate(secretKey, 1));
    }
    
    private String generateSecretKey() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[20];
        random.nextBytes(bytes);
        return Base32.encode(bytes);
    }
    
    private List<String> generateBackupCodes(Long userId) {
        List<String> backupCodes = new ArrayList<>();
        SecureRandom random = new SecureRandom();
        
        for (int i = 0; i < 10; i++) {
            String code = String.format("%08d", random.nextInt(100000000));
            backupCodes.add(code);
            
            // Store hashed backup codes
            MfaBackupCode backupCode = new MfaBackupCode();
            backupCode.setUserId(userId);
            backupCode.setCodeHash(passwordEncoder.encode(code));
            backupCode.setUsed(false);
            mfaBackupCodeRepository.save(backupCode);
        }
        
        return backupCodes;
    }
}
```

---

## Data Protection

### Encryption at Rest

#### Database Encryption
```java
@Entity
@Table(name = "users")
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    @Column(nullable = false)
    @Convert(converter = PasswordConverter.class)
    private String password;
    
    @Column
    @Convert(converter = SensitiveDataConverter.class)
    private String phoneNumber;
    
    @Column
    @Convert(converter = SensitiveDataConverter.class)
    private String address;
}

@Converter
public class SensitiveDataConverter implements AttributeConverter<String, String> {
    
    @Autowired
    private EncryptionService encryptionService;
    
    @Override
    public String convertToDatabaseColumn(String attribute) {
        if (attribute == null) return null;
        return encryptionService.encrypt(attribute);
    }
    
    @Override
    public String convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        return encryptionService.decrypt(dbData);
    }
}

@Service
public class EncryptionService {
    
    @Value("${encryption.secret}")
    private String encryptionSecret;
    
    private Cipher encryptCipher;
    private Cipher decryptCipher;
    
    @PostConstruct
    public void initializeCiphers() throws Exception {
        SecretKeySpec key = new SecretKeySpec(encryptionSecret.getBytes(), "AES");
        
        encryptCipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        encryptCipher.init(Cipher.ENCRYPT_MODE, key);
        
        decryptCipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        decryptCipher.init(Cipher.DECRYPT_MODE, key);
    }
    
    public String encrypt(String plainText) {
        try {
            byte[] encryptedBytes = encryptCipher.doFinal(plainText.getBytes());
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
            throw new EncryptionException("Failed to encrypt data", e);
        }
    }
    
    public String decrypt(String encryptedText) {
        try {
            byte[] encryptedBytes = Base64.getDecoder().decode(encryptedText);
            byte[] decryptedBytes = decryptCipher.doFinal(encryptedBytes);
            return new String(decryptedBytes);
        } catch (Exception e) {
            throw new EncryptionException("Failed to decrypt data", e);
        }
    }
}
```

### Encryption in Transit

#### HTTPS Configuration
```java
// Application properties for HTTPS
server.port=8443
server.ssl.enabled=true
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=${SSL_KEYSTORE_PASSWORD}
server.ssl.key-store-type=PKCS12
server.ssl.key-alias=edubook

# HTTP to HTTPS redirect
server.http.port=8080
security.require-ssl=true

@Configuration
public class HttpsConfig {
    
    @Value("${server.http.port:8080}")
    private int httpPort;
    
    @Value("${server.port:8443}")
    private int httpsPort;
    
    @Bean
    public ServletWebServerFactory servletContainer() {
        TomcatServletWebServerFactory tomcat = new TomcatServletWebServerFactory() {
            @Override
            protected void postProcessContext(Context context) {
                SecurityConstraint securityConstraint = new SecurityConstraint();
                securityConstraint.setUserConstraint("CONFIDENTIAL");
                SecurityCollection collection = new SecurityCollection();
                collection.addPattern("/*");
                securityConstraint.addCollection(collection);
                context.addConstraint(securityConstraint);
            }
        };
        
        tomcat.addAdditionalTomcatConnectors(redirectConnector());
        return tomcat;
    }
    
    private Connector redirectConnector() {
        Connector connector = new Connector("org.apache.coyote.http11.Http11NioProtocol");
        connector.setScheme("http");
        connector.setPort(httpPort);
        connector.setSecure(false);
        connector.setRedirectPort(httpsPort);
        return connector;
    }
}
```

### Data Masking and Anonymization

#### Sensitive Data Handling
```java
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserProfileDto {
    
    private Long id;
    private String email;
    
    @JsonIgnore // Never expose in API responses
    private String password;
    
    @JsonSerialize(using = PhoneNumberMaskingSerializer.class)
    private String phoneNumber;
    
    @JsonSerialize(using = SensitiveDataMaskingSerializer.class)
    private String address;
}

public class PhoneNumberMaskingSerializer extends JsonSerializer<String> {
    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) 
            throws IOException {
        if (value != null && value.length() >= 4) {
            String masked = "*".repeat(value.length() - 4) + value.substring(value.length() - 4);
            gen.writeString(masked);
        } else {
            gen.writeString("****");
        }
    }
}

@Service
public class DataAnonymizationService {
    
    public void anonymizeUserData(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new UserNotFoundException(userId));
        
        // Anonymize personal information
        user.setEmail(generateAnonymousEmail());
        user.setFullName("Anonymous User");
        user.setPhoneNumber(null);
        user.setAddress(null);
        user.setDateOfBirth(null);
        user.setBio("Account deleted");
        
        // Keep essential data for referential integrity
        user.setActive(false);
        user.setDeletedAt(LocalDateTime.now());
        
        userRepository.save(user);
        
        // Anonymize related data
        anonymizeTestResults(userId);
        anonymizeForumPosts(userId);
    }
}
```

---

## Input Validation & Sanitization

### Backend Validation

#### Request Validation
```java
@RestController
@Validated
public class UserController {
    
    @PostMapping("/register")
    public ResponseEntity<ApiResponse> registerUser(
        @Valid @RequestBody RegisterRequest request) {
        
        // Additional business logic validation
        if (userService.existsByEmail(request.getEmail())) {
            throw new ValidationException("Email already exists");
        }
        
        return ResponseEntity.ok(userService.registerUser(request));
    }
}

public class RegisterRequest {
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    @Pattern(regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$", 
             message = "Invalid email format")
    private String email;
    
    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 128, message = "Password must be between 8 and 128 characters")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]", 
             message = "Password must contain uppercase, lowercase, number and special character")
    private String password;
    
    @NotBlank(message = "Full name is required")
    @Size(max = 200, message = "Full name must not exceed 200 characters")
    @Pattern(regexp = "^[a-zA-Z\\s]+$", message = "Full name can only contain letters and spaces")
    private String fullName;
    
    @Pattern(regexp = "^[+]?[1-9]\\d{1,14}$", message = "Invalid phone number format")
    private String phoneNumber;
}
```

#### Custom Validators
```java
@Documented
@Constraint(validatedBy = NoSqlInjectionValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface NoSqlInjection {
    String message() default "Input contains potential SQL injection";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}

public class NoSqlInjectionValidator implements ConstraintValidator<NoSqlInjection, String> {
    
    private static final Pattern SQL_INJECTION_PATTERN = Pattern.compile(
        "('.+(\\s)*(or|and)(\\s)*.')|(--)|(/\\*.*\\*/)|(\\b(select|insert|update|delete|drop|create|alter|exec|execute|union|script)\\b)",
        Pattern.CASE_INSENSITIVE
    );
    
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) return true;
        return !SQL_INJECTION_PATTERN.matcher(value).find();
    }
}

@Documented
@Constraint(validatedBy = NoXssValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface NoXss {
    String message() default "Input contains potential XSS attack";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}

public class NoXssValidator implements ConstraintValidator<NoXss, String> {
    
    private static final Pattern XSS_PATTERN = Pattern.compile(
        "<script[^>]*>.*?</script>|javascript:|onload=|onerror=|onclick=|<iframe|<object|<embed",
        Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );
    
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) return true;
        return !XSS_PATTERN.matcher(value).find();
    }
}
```

### Input Sanitization

#### HTML Sanitization Service
```java
@Service
public class HtmlSanitizationService {
    
    private final PolicyFactory policy;
    
    public HtmlSanitizationService() {
        this.policy = Sanitizers.FORMATTING
            .and(Sanitizers.LINKS)
            .and(Sanitizers.BLOCKS)
            .and(Sanitizers.IMAGES);
    }
    
    public String sanitizeHtml(String input) {
        if (input == null) return null;
        return policy.sanitize(input);
    }
    
    public String stripHtml(String input) {
        if (input == null) return null;
        return Jsoup.clean(input, Whitelist.none());
    }
    
    public String sanitizeForDatabase(String input) {
        if (input == null) return null;
        
        // Remove potentially harmful characters
        String sanitized = input.replaceAll("[<>\"'%;()&+]", "");
        
        // Limit length
        if (sanitized.length() > 1000) {
            sanitized = sanitized.substring(0, 1000);
        }
        
        return sanitized.trim();
    }
}
```

### File Upload Security

#### Secure File Upload Handler
```java
@RestController
@RequestMapping("/api/files")
public class FileUploadController {
    
    private final FileUploadService fileUploadService;
    
    @PostMapping("/upload")
    @PreAuthorize("hasRole('INSTRUCTOR') or hasRole('ADMIN')")
    public ResponseEntity<FileUploadResponse> uploadFile(
        @RequestParam("file") MultipartFile file,
        @RequestParam("type") @Valid @Pattern(regexp = "^(image|document|video)$") String fileType) {
        
        // Validate file
        validateFile(file, fileType);
        
        FileUploadResponse response = fileUploadService.uploadFile(file, fileType);
        return ResponseEntity.ok(response);
    }
    
    private void validateFile(MultipartFile file, String fileType) {
        // Check file size
        if (file.getSize() > getMaxFileSize(fileType)) {
            throw new InvalidFileException("File size exceeds maximum allowed size");
        }
        
        // Check file type
        String contentType = file.getContentType();
        if (!isAllowedContentType(contentType, fileType)) {
            throw new InvalidFileException("File type not allowed");
        }
        
        // Check file extension
        String filename = file.getOriginalFilename();
        if (!isAllowedExtension(filename, fileType)) {
            throw new InvalidFileException("File extension not allowed");
        }
        
        // Scan for malware (if antivirus service is available)
        if (antivirusService.isAvailable()) {
            if (!antivirusService.scanFile(file)) {
                throw new SecurityException("File failed security scan");
            }
        }
    }
    
    private boolean isAllowedContentType(String contentType, String fileType) {
        Map<String, List<String>> allowedTypes = Map.of(
            "image", List.of("image/jpeg", "image/png", "image/gif"),
            "document", List.of("application/pdf", "text/plain", "application/msword"),
            "video", List.of("video/mp4", "video/webm", "video/ogg")
        );
        
        return allowedTypes.getOrDefault(fileType, Collections.emptyList())
            .contains(contentType);
    }
    
    private long getMaxFileSize(String fileType) {
        Map<String, Long> maxSizes = Map.of(
            "image", 5 * 1024 * 1024L,    // 5MB
            "document", 10 * 1024 * 1024L, // 10MB
            "video", 100 * 1024 * 1024L    // 100MB
        );
        
        return maxSizes.getOrDefault(fileType, 1024 * 1024L); // 1MB default
    }
}

@Service
public class FileUploadService {
    
    @Value("${file.upload-dir}")
    private String uploadDir;
    
    public FileUploadResponse uploadFile(MultipartFile file, String fileType) {
        try {
            // Generate secure filename
            String filename = generateSecureFilename(file.getOriginalFilename());
            
            // Create directory path
            Path uploadPath = Paths.get(uploadDir, fileType);
            Files.createDirectories(uploadPath);
            
            // Save file
            Path filePath = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            
            // Set secure permissions (read-only for web server)
            Files.setPosixFilePermissions(filePath, 
                Set.of(PosixFilePermission.OWNER_READ, PosixFilePermission.GROUP_READ));
            
            return FileUploadResponse.builder()
                .filename(filename)
                .originalFilename(file.getOriginalFilename())
                .size(file.getSize())
                .contentType(file.getContentType())
                .url("/api/files/" + fileType + "/" + filename)
                .build();
                
        } catch (IOException e) {
            throw new FileUploadException("Failed to upload file", e);
        }
    }
    
    private String generateSecureFilename(String originalFilename) {
        // Remove path traversal characters
        String sanitized = originalFilename.replaceAll("[^a-zA-Z0-9._-]", "");
        
        // Add timestamp to prevent collisions
        String timestamp = String.valueOf(System.currentTimeMillis());
        
        // Get file extension
        String extension = "";
        int dotIndex = sanitized.lastIndexOf('.');
        if (dotIndex > 0) {
            extension = sanitized.substring(dotIndex);
            sanitized = sanitized.substring(0, dotIndex);
        }
        
        return sanitized + "_" + timestamp + extension;
    }
}
```

---

## Session Management

### Stateless JWT Sessions

#### Token Lifecycle Management
```java
@Service
public class TokenService {
    
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    
    private static final String TOKEN_BLACKLIST_PREFIX = "blacklist:";
    private static final String USER_SESSIONS_PREFIX = "sessions:";
    
    public AuthenticationResponse authenticate(LoginRequest request) {
        // Authenticate user
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        
        // Generate tokens
        String accessToken = jwtTokenProvider.generateAccessToken(userPrincipal);
        String refreshToken = jwtTokenProvider.generateRefreshToken(userPrincipal);
        
        // Store session information
        storeUserSession(userPrincipal.getId(), accessToken, refreshToken);
        
        // Update last login
        updateLastLogin(userPrincipal.getId());
        
        return AuthenticationResponse.builder()
            .accessToken(accessToken)
            .refreshToken(refreshToken)
            .tokenType("Bearer")
            .expiresIn(jwtTokenProvider.getAccessTokenExpiration())
            .user(UserMapper.toDto(userPrincipal))
            .build();
    }
    
    public void logout(String token) {
        // Blacklist the token
        blacklistToken(token);
        
        // Remove from user sessions
        Long userId = jwtTokenProvider.getUserIdFromToken(token);
        removeUserSession(userId, token);
        
        // Log security event
        securityEventService.logLogout(userId, "Manual logout");
    }
    
    public void logoutAllSessions(Long userId) {
        // Get all user sessions
        Set<String> sessions = getUserSessions(userId);
        
        // Blacklist all tokens
        sessions.forEach(this::blacklistToken);
        
        // Clear user sessions
        clearUserSessions(userId);
        
        // Log security event
        securityEventService.logLogout(userId, "Logout all sessions");
    }
    
    public boolean isTokenBlacklisted(String token) {
        String key = TOKEN_BLACKLIST_PREFIX + token;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
    
    private void blacklistToken(String token) {
        String key = TOKEN_BLACKLIST_PREFIX + token;
        long expiration = jwtTokenProvider.getTokenExpiration(token);
        long ttl = expiration - System.currentTimeMillis();
        
        if (ttl > 0) {
            redisTemplate.opsForValue().set(key, "true", 
                Duration.ofMilliseconds(ttl));
        }
    }
    
    private void storeUserSession(Long userId, String accessToken, String refreshToken) {
        String key = USER_SESSIONS_PREFIX + userId;
        String sessionData = accessToken + ":" + refreshToken;
        
        redisTemplate.opsForSet().add(key, sessionData);
        redisTemplate.expire(key, Duration.ofDays(30)); // Refresh token expiry
    }
}
```

### Session Security

#### Concurrent Session Control
```java
@Component
public class ConcurrentSessionFilter extends OncePerRequestFilter {
    
    @Autowired
    private TokenService tokenService;
    
    @Value("${security.max-sessions-per-user:3}")
    private int maxSessionsPerUser;
    
    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain) throws ServletException, IOException {
        
        String token = getTokenFromRequest(request);
        
        if (token != null && jwtTokenProvider.validateToken(token)) {
            Long userId = jwtTokenProvider.getUserIdFromToken(token);
            
            // Check session limit
            if (tokenService.getUserSessionCount(userId) > maxSessionsPerUser) {
                // Remove oldest session
                tokenService.removeOldestSession(userId);
            }
            
            // Check if token is blacklisted
            if (tokenService.isTokenBlacklisted(token)) {
                response.setStatus(HttpStatus.UNAUTHORIZED.value());
                response.getWriter().write("{\"error\": \"Token is blacklisted\"}");
                return;
            }
        }
        
        filterChain.doFilter(request, response);
    }
}
```

---

## API Security

### Rate Limiting

#### Implementation with Redis
```java
@Component
public class RateLimitingFilter extends OncePerRequestFilter {
    
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    
    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain) throws ServletException, IOException {
        
        String clientId = getClientIdentifier(request);
        String endpoint = request.getRequestURI();
        
        RateLimitConfig config = getRateLimitConfig(endpoint);
        
        if (!isAllowed(clientId, endpoint, config)) {
            response.setStatus(429); // Too Many Requests
            response.setHeader("X-RateLimit-Limit", String.valueOf(config.getLimit()));
            response.setHeader("X-RateLimit-Remaining", "0");
            response.setHeader("X-RateLimit-Reset", String.valueOf(getResetTime(clientId, endpoint)));
            response.getWriter().write("{\"error\": \"Rate limit exceeded\"}");
            return;
        }
        
        filterChain.doFilter(request, response);
    }
    
    private boolean isAllowed(String clientId, String endpoint, RateLimitConfig config) {
        String key = "rate_limit:" + clientId + ":" + endpoint;
        String currentCount = redisTemplate.opsForValue().get(key);
        
        if (currentCount == null) {
            redisTemplate.opsForValue().set(key, "1", Duration.ofSeconds(config.getWindowSize()));
            return true;
        }
        
        int count = Integer.parseInt(currentCount);
        if (count >= config.getLimit()) {
            return false;
        }
        
        redisTemplate.opsForValue().increment(key);
        return true;
    }
    
    private RateLimitConfig getRateLimitConfig(String endpoint) {
        // Different limits for different endpoints
        if (endpoint.startsWith("/api/auth/login")) {
            return new RateLimitConfig(5, 300); // 5 requests per 5 minutes
        } else if (endpoint.startsWith("/api/auth/")) {
            return new RateLimitConfig(10, 300); // 10 requests per 5 minutes
        } else if (endpoint.startsWith("/api/")) {
            return new RateLimitConfig(100, 60); // 100 requests per minute
        }
        
        return new RateLimitConfig(1000, 60); // Default limit
    }
    
    private String getClientIdentifier(HttpServletRequest request) {
        // Try to get user ID from token first
        String token = getTokenFromRequest(request);
        if (token != null && jwtTokenProvider.validateToken(token)) {
            return "user:" + jwtTokenProvider.getUserIdFromToken(token);
        }
        
        // Fall back to IP address
        return "ip:" + getClientIpAddress(request);
    }
    
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
}
```

### API Input Validation

#### Request Size Limiting
```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Bean
    public FilterRegistrationBean<RequestSizeLimitFilter> requestSizeLimitFilter() {
        FilterRegistrationBean<RequestSizeLimitFilter> registration = 
            new FilterRegistrationBean<>();
        registration.setFilter(new RequestSizeLimitFilter());
        registration.addUrlPatterns("/api/*");
        return registration;
    }
}

public class RequestSizeLimitFilter extends OncePerRequestFilter {
    
    private static final long MAX_REQUEST_SIZE = 10 * 1024 * 1024; // 10MB
    
    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain) throws ServletException, IOException {
        
        long contentLength = request.getContentLengthLong();
        
        if (contentLength > MAX_REQUEST_SIZE) {
            response.setStatus(HttpStatus.PAYLOAD_TOO_LARGE.value());
            response.getWriter().write("{\"error\": \"Request too large\"}");
            return;
        }
        
        filterChain.doFilter(request, response);
    }
}
```

### CORS Configuration

#### Secure CORS Setup
```java
@Configuration
public class CorsConfig {
    
    @Value("${app.cors.allowed-origins}")
    private List<String> allowedOrigins;
    
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Allowed origins (don't use * in production)
        configuration.setAllowedOrigins(allowedOrigins);
        
        // Allowed methods
        configuration.setAllowedMethods(Arrays.asList(
            "GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"
        ));
        
        // Allowed headers
        configuration.setAllowedHeaders(Arrays.asList(
            "Authorization", "Content-Type", "X-Requested-With", 
            "Accept", "Origin", "Access-Control-Request-Method",
            "Access-Control-Request-Headers"
        ));
        
        // Expose headers
        configuration.setExposedHeaders(Arrays.asList(
            "X-Total-Count", "X-Total-Pages", "Access-Control-Allow-Origin"
        ));
        
        // Allow credentials
        configuration.setAllowCredentials(true);
        
        // Max age
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        
        return source;
    }
}
```

---

## Database Security

### SQL Injection Prevention

#### Parameterized Queries
```java
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    // Safe: Using JPA method names
    Optional<User> findByEmailAndActive(String email, boolean active);
    
    // Safe: Using @Query with parameters
    @Query("SELECT u FROM User u WHERE u.email = :email AND u.role = :role")
    List<User> findByEmailAndRole(@Param("email") String email, @Param("role") UserRole role);
    
    // Safe: Using native query with parameters
    @Query(value = "SELECT * FROM users u WHERE u.created_date BETWEEN :startDate AND :endDate", 
           nativeQuery = true)
    List<User> findUsersCreatedBetween(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate);
    
    // Avoid: String concatenation (vulnerable to SQL injection)
    // @Query("SELECT u FROM User u WHERE u.email = '" + email + "'") // DON'T DO THIS
}

@Service
public class CourseSearchService {
    
    @Autowired
    private EntityManager entityManager;
    
    public List<Course> searchCourses(String keyword, String category, String difficulty) {
        StringBuilder queryBuilder = new StringBuilder();
        queryBuilder.append("SELECT c FROM Course c WHERE c.active = true");
        
        Map<String, Object> parameters = new HashMap<>();
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            queryBuilder.append(" AND (c.title LIKE :keyword OR c.description LIKE :keyword)");
            parameters.put("keyword", "%" + keyword + "%");
        }
        
        if (category != null && !category.trim().isEmpty()) {
            queryBuilder.append(" AND c.category.name = :category");
            parameters.put("category", category);
        }
        
        if (difficulty != null && !difficulty.trim().isEmpty()) {
            queryBuilder.append(" AND c.difficultyLevel = :difficulty");
            parameters.put("difficulty", DifficultyLevel.valueOf(difficulty));
        }
        
        TypedQuery<Course> query = entityManager.createQuery(queryBuilder.toString(), Course.class);
        
        parameters.forEach(query::setParameter);
        
        return query.getResultList();
    }
}
```

### Database Access Control

#### Database User Privileges
```sql
-- Create application-specific database user
CREATE USER 'edubook_app'@'localhost' IDENTIFIED BY 'strong_password_here';

-- Grant minimal necessary privileges
GRANT SELECT, INSERT, UPDATE ON edubook.* TO 'edubook_app'@'localhost';

-- Grant DELETE only on specific tables where needed
GRANT DELETE ON edubook.user_sessions TO 'edubook_app'@'localhost';
GRANT DELETE ON edubook.password_reset_tokens TO 'edubook_app'@'localhost';

-- No DDL privileges (CREATE, DROP, ALTER)
-- No GRANT privileges
-- No FILE privileges

-- For read-only operations (analytics, reporting)
CREATE USER 'edubook_readonly'@'localhost' IDENTIFIED BY 'readonly_password';
GRANT SELECT ON edubook.* TO 'edubook_readonly'@'localhost';

-- Flush privileges
FLUSH PRIVILEGES;
```

#### Connection Pool Security
```properties
# HikariCP security configuration
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.idle-timeout=300000
spring.datasource.hikari.max-lifetime=1200000
spring.datasource.hikari.connection-timeout=20000
spring.datasource.hikari.leak-detection-threshold=60000

# SSL connection
spring.datasource.url=jdbc:mysql://localhost:3306/edubook?useSSL=true&requireSSL=true&serverTimezone=UTC

# Connection validation
spring.datasource.hikari.connection-test-query=SELECT 1
spring.datasource.hikari.validation-timeout=3000
```

---

## Frontend Security

### Content Security Policy (CSP)

#### CSP Header Configuration
```java
@Configuration
public class SecurityHeadersConfig {
    
    @Bean
    public FilterRegistrationBean<SecurityHeadersFilter> securityHeadersFilter() {
        FilterRegistrationBean<SecurityHeadersFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new SecurityHeadersFilter());
        registration.addUrlPatterns("/*");
        return registration;
    }
}

public class SecurityHeadersFilter implements Filter {
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) 
            throws IOException, ServletException {
        
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // Content Security Policy
        httpResponse.setHeader("Content-Security-Policy",
            "default-src 'self'; " +
            "script-src 'self' 'unsafe-inline' https://cdnjs.cloudflare.com; " +
            "style-src 'self' 'unsafe-inline' https://fonts.googleapis.com; " +
            "font-src 'self' https://fonts.gstatic.com; " +
            "img-src 'self' data: https:; " +
            "connect-src 'self'; " +
            "frame-ancestors 'none'; " +
            "base-uri 'self';"
        );
        
        // Other security headers
        httpResponse.setHeader("X-Content-Type-Options", "nosniff");
        httpResponse.setHeader("X-Frame-Options", "DENY");
        httpResponse.setHeader("X-XSS-Protection", "1; mode=block");
        httpResponse.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        httpResponse.setHeader("Permissions-Policy", 
            "camera=(), microphone=(), geolocation=(), payment=()");
        
        chain.doFilter(request, response);
    }
}
```

### XSS Prevention

#### React Security Best Practices
```jsx
// Safe: React automatically escapes content
const CourseTitle = ({ title }) => {
    return <h1>{title}</h1>; // Safe - React escapes by default
};

// Dangerous: Using dangerouslySetInnerHTML without sanitization
const UnsafeComponent = ({ htmlContent }) => {
    // DON'T DO THIS without sanitization
    return <div dangerouslySetInnerHTML={{ __html: htmlContent }} />;
};

// Safe: Sanitized HTML content
const SafeHtmlComponent = ({ htmlContent }) => {
    const sanitizedHtml = DOMPurify.sanitize(htmlContent, {
        ALLOWED_TAGS: ['b', 'i', 'em', 'strong', 'p', 'br'],
        ALLOWED_ATTR: []
    });
    
    return <div dangerouslySetInnerHTML={{ __html: sanitizedHtml }} />;
};

// Input sanitization utility
class InputSanitizer {
    static sanitizeText(input) {
        if (!input) return '';
        
        return input
            .replace(/[<>]/g, '') // Remove angle brackets
            .replace(/javascript:/gi, '') // Remove javascript protocol
            .replace(/on\w+=/gi, '') // Remove event handlers
            .trim();
    }
    
    static sanitizeHtml(input) {
        return DOMPurify.sanitize(input, {
            ALLOWED_TAGS: ['b', 'i', 'em', 'strong', 'p', 'br', 'ul', 'ol', 'li'],
            ALLOWED_ATTR: ['href'],
            ALLOWED_URI_REGEXP: /^https?:\/\//
        });
    }
}
```

### Secure Local Storage

#### Token Storage Best Practices
```jsx
// Secure token storage utility
class SecureStorage {
    // Use sessionStorage for sensitive tokens (cleared on tab close)
    static setAccessToken(token) {
        sessionStorage.setItem('accessToken', token);
    }
    
    static getAccessToken() {
        return sessionStorage.getItem('accessToken');
    }
    
    static removeAccessToken() {
        sessionStorage.removeItem('accessToken');
    }
    
    // Use localStorage for less sensitive, long-lived data
    static setUserPreferences(preferences) {
        localStorage.setItem('userPreferences', JSON.stringify(preferences));
    }
    
    static getUserPreferences() {
        const prefs = localStorage.getItem('userPreferences');
        return prefs ? JSON.parse(prefs) : null;
    }
    
    // Clear all storage on logout
    static clearAll() {
        sessionStorage.clear();
        localStorage.removeItem('userPreferences');
        localStorage.removeItem('theme');
    }
}

// Authentication service with secure storage
class AuthService {
    static async login(credentials) {
        try {
            const response = await api.post('/auth/login', credentials);
            const { accessToken, refreshToken, user } = response.data;
            
            // Store tokens securely
            SecureStorage.setAccessToken(accessToken);
            
            // Store refresh token in httpOnly cookie (server-side)
            // Don't store refresh token in localStorage
            
            // Store non-sensitive user data
            SecureStorage.setUserPreferences({
                theme: user.theme,
                language: user.language
            });
            
            return { success: true, user };
        } catch (error) {
            throw new Error(error.response?.data?.message || 'Login failed');
        }
    }
    
    static logout() {
        // Clear client-side storage
        SecureStorage.clearAll();
        
        // Notify server to invalidate tokens
        api.post('/auth/logout').catch(() => {
            // Handle error silently on logout
        });
    }
}
```

---

## Infrastructure Security

### Network Security

#### Firewall Configuration
```bash
# UFW (Uncomplicated Firewall) configuration
sudo ufw --force reset
sudo ufw default deny incoming
sudo ufw default allow outgoing

# SSH access (change port from default 22)
sudo ufw allow 2222/tcp comment 'SSH'

# HTTP/HTTPS
sudo ufw allow 80/tcp comment 'HTTP'
sudo ufw allow 443/tcp comment 'HTTPS'

# Application port (internal only)
sudo ufw allow from 10.0.0.0/8 to any port 8080 comment 'App Internal'

# Database port (localhost only)
sudo ufw allow from 127.0.0.1 to any port 3306 comment 'MySQL Local'

# Monitoring
sudo ufw allow from 10.0.0.0/8 to any port 9090 comment 'Prometheus'

# Enable firewall
sudo ufw --force enable

# Check status
sudo ufw status verbose
```

#### Nginx Security Configuration
```nginx
# Security-focused nginx configuration
server {
    listen 443 ssl http2;
    server_name edubook.example.com;
    
    # SSL Configuration
    ssl_certificate /etc/letsencrypt/live/edubook.example.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/edubook.example.com/privkey.pem;
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers ECDHE-RSA-AES256-GCM-SHA512:DHE-RSA-AES256-GCM-SHA512:ECDHE-RSA-AES256-GCM-SHA384;
    ssl_prefer_server_ciphers off;
    ssl_session_cache shared:SSL:10m;
    ssl_session_timeout 10m;
    
    # Security Headers
    add_header Strict-Transport-Security "max-age=31536000; includeSubDomains; preload" always;
    add_header X-Frame-Options "DENY" always;
    add_header X-Content-Type-Options "nosniff" always;
    add_header X-XSS-Protection "1; mode=block" always;
    add_header Referrer-Policy "strict-origin-when-cross-origin" always;
    add_header Content-Security-Policy "default-src 'self'; script-src 'self' 'unsafe-inline'; style-src 'self' 'unsafe-inline'; img-src 'self' data: https:;" always;
    
    # Hide server information
    server_tokens off;
    
    # Rate limiting
    limit_req_zone $binary_remote_addr zone=api:10m rate=10r/s;
    limit_req_zone $binary_remote_addr zone=login:10m rate=5r/m;
    
    # Client body size limit
    client_max_body_size 10M;
    
    # Timeouts
    client_body_timeout 12;
    client_header_timeout 12;
    send_timeout 10;
    
    # Buffer overflow attacks prevention
    client_body_buffer_size 1K;
    client_header_buffer_size 1k;
    client_max_body_size 1k;
    large_client_header_buffers 2 1k;
    
    # API endpoints with rate limiting
    location /api/auth/login {
        limit_req zone=login burst=3 nodelay;
        proxy_pass http://backend;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
    
    location /api/ {
        limit_req zone=api burst=20 nodelay;
        proxy_pass http://backend;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
    
    # Block common attack patterns
    location ~* \.(php|asp|aspx|jsp)$ {
        deny all;
        return 444;
    }
    
    # Block access to sensitive files
    location ~ /\. {
        deny all;
        return 444;
    }
    
    location ~ /(config|logs|backup) {
        deny all;
        return 444;
    }
}
```

### Container Security

#### Secure Dockerfile
```dockerfile
# Multi-stage build for security
FROM openjdk:11-jre-slim as base

# Create non-root user
RUN groupadd -r edubook && useradd -r -g edubook edubook

# Install security updates
RUN apt-get update && \
    apt-get upgrade -y && \
    apt-get install -y --no-install-recommends \
        curl \
        ca-certificates && \
    apt-get clean && \
    rm -rf /var/lib/apt/lists/*

# Create app directory
WORKDIR /app

# Copy application files
COPY --chown=edubook:edubook target/edubook-backend.jar app.jar

# Set proper permissions
RUN chmod 444 app.jar

# Switch to non-root user
USER edubook

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health || exit 1

# Expose port
EXPOSE 8080

# Run application
ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
```

#### Docker Compose Security
```yaml
version: '3.8'

services:
  edubook-backend:
    image: edubook/backend:latest
    container_name: edubook-backend
    restart: unless-stopped
    
    # Security options
    user: "1000:1000"
    read_only: true
    security_opt:
      - no-new-privileges:true
    cap_drop:
      - ALL
    cap_add:
      - NET_BIND_SERVICE
    
    # Resource limits
    deploy:
      resources:
        limits:
          cpus: '1.0'
          memory: 1G
        reservations:
          cpus: '0.5'
          memory: 512M
    
    # Temporary filesystems for writable directories
    tmpfs:
      - /tmp:noexec,nosuid,size=100m
      - /var/tmp:noexec,nosuid,size=50m
    
    # Environment variables from secrets
    environment:
      - DB_PASSWORD_FILE=/run/secrets/db_password
      - JWT_SECRET_FILE=/run/secrets/jwt_secret
    
    secrets:
      - db_password
      - jwt_secret
    
    # Network isolation
    networks:
      - backend
    
    # Health check
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8080/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 3
      start_period: 40s

secrets:
  db_password:
    file: ./secrets/db_password.txt
  jwt_secret:
    file: ./secrets/jwt_secret.txt

networks:
  backend:
    driver: bridge
    internal: true
```

---

This comprehensive security guide covers all major security aspects of the EduBook platform. Implementation of these security measures ensures robust protection against common threats and vulnerabilities while maintaining system usability and performance.
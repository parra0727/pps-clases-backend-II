package co.edu.cesde.pps.web.controller;

import co.edu.cesde.pps.application.AuthApplicationService;
import co.edu.cesde.pps.dto.UserDTO;
import co.edu.cesde.pps.model.UserSession;
import co.edu.cesde.pps.web.dto.request.LoginRequest;
import co.edu.cesde.pps.web.dto.request.RegisterRequest;
import co.edu.cesde.pps.web.dto.response.AuthSessionResponse;
import co.edu.cesde.pps.web.dto.response.UserResponse;
import co.edu.cesde.pps.web.mapper.WebResponseMapper;
import co.edu.cesde.pps.web.security.BearerTokenExtractor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiRoutes.AUTH)
public class AuthController {

    private final AuthApplicationService authService;
    private final WebResponseMapper responseMapper;
    private final BearerTokenExtractor tokenExtractor;

    public AuthController(AuthApplicationService authService,
                          WebResponseMapper responseMapper,
                          BearerTokenExtractor tokenExtractor) {
        this.authService = authService;
        this.responseMapper = responseMapper;
        this.tokenExtractor = tokenExtractor;
    }

    @PostMapping("/guest-session")
    public ResponseEntity<AuthSessionResponse> createGuestSession() {
        UserSession session = authService.createGuestSession();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(responseMapper.toAuthSessionResponse(session));
    }

    @PostMapping("/register")
    public ResponseEntity<AuthSessionResponse> register(@Valid @RequestBody RegisterRequest request) {
        UserSession session = authService.register(
                request.email(), request.password(),
                request.firstName(), request.lastName(), request.phone());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(responseMapper.toAuthSessionResponse(session));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthSessionResponse> login(@Valid @RequestBody LoginRequest request) {
        UserSession session = authService.login(request.email(), request.password());
        return ResponseEntity.ok(responseMapper.toAuthSessionResponse(session));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(HttpServletRequest request) {
        String token = tokenExtractor.extractOrThrow(request);
        UserDTO user = authService.getCurrentUser(token);
        return ResponseEntity.ok(responseMapper.toUserResponse(user));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        String token = tokenExtractor.extractOrThrow(request);
        authService.logout(token);
        return ResponseEntity.noContent().build();
    }
}

package co.edu.cesde.pps.web.controller;

import co.edu.cesde.pps.application.AdminUserApplicationService;
import co.edu.cesde.pps.dto.UserDTO;
import co.edu.cesde.pps.web.dto.request.CreateAdminUserRequest;
import co.edu.cesde.pps.web.dto.request.UpdateAdminUserRequest;
import co.edu.cesde.pps.web.dto.response.UserResponse;
import co.edu.cesde.pps.web.mapper.WebResponseMapper;
import co.edu.cesde.pps.web.security.AdminAccessGuard;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(ApiRoutes.ADMIN_USERS)
public class AdminUserController {

    private final AdminUserApplicationService adminUserService;
    private final WebResponseMapper responseMapper;
    private final AdminAccessGuard adminAccessGuard;

    public AdminUserController(AdminUserApplicationService adminUserService,
                                WebResponseMapper responseMapper,
                                AdminAccessGuard adminAccessGuard) {
        this.adminUserService = adminUserService;
        this.responseMapper = responseMapper;
        this.adminAccessGuard = adminAccessGuard;
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers(HttpServletRequest request) {
        adminAccessGuard.requireAdmin(request);
        List<UserDTO> users = adminUserService.getAllUsers();
        return ResponseEntity.ok(responseMapper.toUserResponseList(users));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable Long userId, HttpServletRequest request) {
        adminAccessGuard.requireAdmin(request);
        UserDTO user = adminUserService.getUserById(userId);
        return ResponseEntity.ok(responseMapper.toUserResponse(user));
    }

    @PostMapping
    public ResponseEntity<UserResponse> createAdminUser(
            @Valid @RequestBody CreateAdminUserRequest body,
            HttpServletRequest request) {
        adminAccessGuard.requireAdmin(request);
        UserDTO user = adminUserService.createAdminUser(
                body.email(), body.password(),
                body.firstName(), body.lastName(), body.phone());
        return ResponseEntity.status(HttpStatus.CREATED).body(responseMapper.toUserResponse(user));
    }

    @PutMapping("/{userId}")
    public ResponseEntity<UserResponse> updateAdminUser(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateAdminUserRequest body,
            HttpServletRequest request) {
        adminAccessGuard.requireAdmin(request);
        UserDTO user = adminUserService.updateAdminUser(
                userId, body.firstName(), body.lastName(), body.phone());
        return ResponseEntity.ok(responseMapper.toUserResponse(user));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable Long userId, HttpServletRequest request) {
        adminAccessGuard.requireAdmin(request);
        adminUserService.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }
}

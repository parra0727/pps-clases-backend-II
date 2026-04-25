package co.edu.cesde.pps.web.controller;

import co.edu.cesde.pps.application.UserProfileApplicationService;
import co.edu.cesde.pps.dto.UserDTO;
import co.edu.cesde.pps.web.dto.request.ChangeMyPasswordRequest;
import co.edu.cesde.pps.web.dto.request.UpdateMyProfileRequest;
import co.edu.cesde.pps.web.dto.response.UserResponse;
import co.edu.cesde.pps.web.mapper.WebResponseMapper;
import co.edu.cesde.pps.web.security.BearerTokenExtractor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiRoutes.ME)
public class UserProfileController {

    private final UserProfileApplicationService profileService;
    private final WebResponseMapper responseMapper;
    private final BearerTokenExtractor tokenExtractor;

    public UserProfileController(UserProfileApplicationService profileService,
                                  WebResponseMapper responseMapper,
                                  BearerTokenExtractor tokenExtractor) {
        this.profileService = profileService;
        this.responseMapper = responseMapper;
        this.tokenExtractor = tokenExtractor;
    }

    @GetMapping
    public ResponseEntity<UserResponse> getMyProfile(HttpServletRequest request) {
        String token = tokenExtractor.extractOrThrow(request);
        UserDTO user = profileService.getMyProfile(token);
        return ResponseEntity.ok(responseMapper.toUserResponse(user));
    }

    @PutMapping
    public ResponseEntity<UserResponse> updateMyProfile(
            @Valid @RequestBody UpdateMyProfileRequest body,
            HttpServletRequest request) {
        String token = tokenExtractor.extractOrThrow(request);
        UserDTO user = profileService.updateMyProfile(
                token, body.firstName(), body.lastName(), body.phone());
        return ResponseEntity.ok(responseMapper.toUserResponse(user));
    }

    @PostMapping("/change-password")
    public ResponseEntity<Void> changeMyPassword(
            @Valid @RequestBody ChangeMyPasswordRequest body,
            HttpServletRequest request) {
        String token = tokenExtractor.extractOrThrow(request);
        profileService.changeMyPassword(token, body.currentPassword(), body.newPassword());
        return ResponseEntity.noContent().build();
    }
}

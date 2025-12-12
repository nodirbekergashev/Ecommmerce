package uz.pdp.ecommerce.controller.auth;


import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uz.pdp.ecommerce.dto.auth.AuthResponse;
import uz.pdp.ecommerce.dto.auth.UserLoginDto;
import uz.pdp.ecommerce.dto.user.UserCreateDto;
import uz.pdp.ecommerce.service.auth.AuthService;


@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication Management", description = "API endpoints for managing login and register")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody UserLoginDto loginDto) {
        AuthResponse authResponse = authService.login(loginDto);
        return ResponseEntity.ok(authResponse);
    }

    @PostMapping("/register")
    public ResponseEntity<Void> register(@RequestBody UserCreateDto userCreateDto) {
        authService.register(userCreateDto);
        return ResponseEntity.ok().build();
    }
}

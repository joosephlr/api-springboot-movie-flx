package dev.flix.controller;

import dev.flix.config.TokenService;
import dev.flix.controller.request.LoginRequest;
import dev.flix.controller.request.RegisterUserRequest;
import dev.flix.controller.response.LoginResponse;
import dev.flix.controller.response.RegisterUserResponse;
import dev.flix.entity.User;
import dev.flix.exception.UsernameOrPasswordInvalidException;
import dev.flix.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

/**
 * AuthController da aplicação Flix.
 *
 * Para facilitar os testes das rotas de autenticação, há exemplos de comandos curl
 * para registro e login em uma pasta chamada "curl-examples" na raiz do projeto.
 *
 * Exemplo de comando para registrar um usuário:
 *
 *   curl -X POST http://localhost:8080/auth/register \\
 *     -H "Content-Type: application/json" \\
 *     -d '{"name": "Renan", "email": "renanlessa@gmail.com", "password": "123"}'
 *
 * Exemplo de comando para login:
 *
 *   curl -X POST http://localhost:8080/auth/login \\
 *     -H "Content-Type: application/json" \\
 *     -d '{"email": "renanlessa@gmail.com", "password": "123"}'
 *
 * Estes comandos também estarão presentes nos scripts da pasta curl-examples.
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final TokenService tokenService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    @RequestMapping(value = "/validate", method = RequestMethod.HEAD)
    public ResponseEntity<Void> validateToken() {
        return ResponseEntity.ok().build();
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        try {
            UsernamePasswordAuthenticationToken userAndPass = new UsernamePasswordAuthenticationToken(request.email(), request.password());
            Authentication authenticate = authenticationManager.authenticate(userAndPass);

            User user = (User) authenticate.getPrincipal();

            String token = tokenService.generateToken(user);

            return ResponseEntity.ok(new LoginResponse(token));
        } catch (BadCredentialsException e) {
            throw new UsernameOrPasswordInvalidException("Usuário ou senha inválidos.");
        }
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterUserResponse> register(@Valid @RequestBody RegisterUserRequest request) {
        User newUser = new User();
        newUser.setPassword(passwordEncoder.encode(request.password()));
        newUser.setName(request.name());
        newUser.setEmail(request.email());

        userRepository.save(newUser);

        return ResponseEntity.status(HttpStatus.CREATED).body(new RegisterUserResponse(newUser.getName(), newUser.getEmail()));
    }
}

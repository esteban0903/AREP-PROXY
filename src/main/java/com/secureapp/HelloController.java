package com.secureapp;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@CrossOrigin(origins = "*") // evita problemas con Apache luego
public class HelloController {

private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

// Usuario simulado (puedes mejorar luego con BD)
private final String storedUser = "admin";
private final String storedPassword = encoder.encode("1234");

@GetMapping("/")
public Map<String, Object> index() {
    return responseBody("ok", "Secure API running", null);
}

@GetMapping("/secure")
public Map<String, Object> secure() {
    return responseBody("ok", "Acceso autorizado", null);
}

@PostMapping("/login")
public ResponseEntity<Map<String, Object>> login(@RequestBody User user, HttpServletRequest request) {

    if (user == null || user.getUsername() == null || user.getPassword() == null) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(responseBody("error", "Credenciales incompletas", null));
    }

    if (user.getUsername().equals(storedUser) &&
        encoder.matches(user.getPassword(), storedPassword)) {

        Authentication authentication = new UsernamePasswordAuthenticationToken(
            user.getUsername(),
            null,
            AuthorityUtils.createAuthorityList("ROLE_USER")
        );

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        request.getSession(true).setAttribute(
            HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
            context
        );

        return ResponseEntity.ok(responseBody("ok", "Login exitoso", user.getUsername()));
    }

    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
        .body(responseBody("error", "Credenciales incorrectas", null));
}

@PostMapping("/logout")
public Map<String, Object> logout(HttpServletRequest request) {
    SecurityContextHolder.clearContext();

    if (request.getSession(false) != null) {
        request.getSession(false).invalidate();
    }

    return responseBody("ok", "Sesion finalizada", null);
}

private Map<String, Object> responseBody(String status, String message, String user) {
    Map<String, Object> response = new LinkedHashMap<>();
    response.put("status", status);
    response.put("message", message);
    response.put("timestamp", Instant.now().toString());

    if (user != null) {
        response.put("user", user);
    }

    return response;
}

}

package com.secureapp;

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
public String index() {
    return "Secure API running ";
}

@GetMapping("/secure")
public String secure() {
    return "Acceso autorizado";
}

@PostMapping("/login")
public String login(@RequestBody User user, HttpServletRequest request) {

    if (user == null || user.getUsername() == null || user.getPassword() == null) {
        return "Credenciales incorrectas ";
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

        return "Login exitoso ✅";
    }

    return "Credenciales incorrectas ";
}

}

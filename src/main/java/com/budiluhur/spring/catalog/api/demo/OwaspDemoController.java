package com.budiluhur.spring.catalog.api.demo;

import com.budiluhur.spring.catalog.api.config.JwtUtils;
import com.budiluhur.spring.catalog.api.dto.AuthResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Profile("owasp-demo")
@RestController
@RequestMapping("/api")
public class OwaspDemoController {
    private final JwtUtils jwtUtils;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final Map<String, String> passwordHashes;
    private final Map<Integer, DemoOrder> orders = Map.of(
            101, new DemoOrder(101, "alice", "Pesanan Alice"),
            102, new DemoOrder(102, "bob", "Pesanan Bob"));
    private final JdbcTemplate demoJdbc;

    public OwaspDemoController(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
        // These are disposable teaching accounts, not application users.
        this.passwordHashes = Map.of(
                "alice", passwordEncoder.encode("alice123"),
                "bob", passwordEncoder.encode("bob123"));

        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("org.h2.Driver");
        dataSource.setUrl("jdbc:h2:mem:search-" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
        dataSource.setUsername("sa");
        dataSource.setPassword("");
        demoJdbc = new JdbcTemplate(dataSource);
        demoJdbc.execute("CREATE TABLE demo_items (id INT PRIMARY KEY, name VARCHAR(100))");
        demoJdbc.update("INSERT INTO demo_items (id, name) VALUES (?, ?)", 1, "Laptop");
        demoJdbc.update("INSERT INTO demo_items (id, name) VALUES (?, ?)", 2, "Mouse");
    }

    public record DemoLogin(@NotBlank @Size(max = 50) String username,
                            @NotBlank @Size(max = 100) String password) {}

    public record DemoOrder(int id, String owner, String description) {}

    public record DemoItem(int id, String name) {}

    @PostMapping("/auth/demo-login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody DemoLogin request) {
        String hash = passwordHashes.get(request.username());
        if (hash == null || !passwordEncoder.matches(request.password(), hash)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(new AuthResponse(jwtUtils.generateToken(request.username())));
    }

    @GetMapping("/demo/orders/vulnerable/{id}")
    public DemoOrder vulnerableOrder(@PathVariable int id) {
        return findOrder(id);
    }

    @GetMapping("/demo/orders/fixed/{id}")
    public DemoOrder fixedOrder(@PathVariable int id, Authentication authentication) {
        DemoOrder order = findOrder(id);
        if (!order.owner().equals(authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return order;
    }

    private DemoOrder findOrder(int id) {
        DemoOrder order = orders.get(id);
        if (order == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return order;
    }

    @GetMapping("/demo/search/vulnerable")
    public List<DemoItem> vulnerableSearch(@RequestParam String name) {
        // Deliberately unsafe, confined to this profile's disposable H2 database.
        String sql = "SELECT id, name FROM demo_items WHERE name = '" + name + "'";
        return demoJdbc.query(sql, (rs, row) -> new DemoItem(rs.getInt("id"), rs.getString("name")));
    }

    @GetMapping("/demo/search/fixed")
    public List<DemoItem> fixedSearch(@RequestParam String name) {
        return demoJdbc.query("SELECT id, name FROM demo_items WHERE name = ?",
                (rs, row) -> new DemoItem(rs.getInt("id"), rs.getString("name")), name);
    }
}

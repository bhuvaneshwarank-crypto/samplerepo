// package org.example.lcma.config;

// import org.example.lcma.model.Role;
// import org.example.lcma.repository.RoleRepository;
// import org.springframework.boot.CommandLineRunner;
// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.core.annotation.Order;
// import java.util.Arrays;
// import java.util.List;

// @Configuration
// public class DataInitializer {
    
//     @Bean
//     @Order(1)
//     public CommandLineRunner initRoles(RoleRepository roleRepository) {
//         return args -> {
//             // Define default roles
//             List<String> defaultRoles = Arrays.asList("ROLE_USER", "ROLE_ADMIN");
            
//             // Check and create roles if they don't exist
//             for (String roleName : defaultRoles) {
//                 if (!roleRepository.existsByName(roleName)) {
//                     Role role = new Role(roleName, "Default " + roleName + " role");
//                     roleRepository.save(role);
//                 }
//             }
//         };
//     }
// }

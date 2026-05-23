// package org.example.lcma.service;

// import org.example.lcma.model.Role;
// import org.example.lcma.model.User;
// import org.example.lcma.repository.RoleRepository;
// import org.example.lcma.repository.UserRepository;
// import org.slf4j.Logger;
// import org.slf4j.LoggerFactory;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.CommandLineRunner;
// import org.springframework.security.crypto.password.PasswordEncoder;
// import org.springframework.stereotype.Component;
// import org.springframework.transaction.annotation.Transactional;

// import java.util.HashSet;
// import java.util.Set;

// /**
//  * Service to initialize default roles and users in the database.
//  * This runs on application startup.
//  */
// @Component
// public class DataInitializationService implements CommandLineRunner {

//     private static final Logger logger = LoggerFactory.getLogger(DataInitializationService.class);

//     @Autowired
//     private RoleRepository roleRepository;

//     @Autowired
//     private UserRepository userRepository;

//     @Autowired
//     private PasswordEncoder passwordEncoder;

//     @Override
//     @Transactional
//     public void run(String... args) throws Exception {
//         initializeRoles();
//         initializeUsers();
//     }

//     private void initializeRoles() {
//         // Create ADMIN role
//         if (!roleRepository.existsByName("ADMIN")) {
//             Role adminRole = new Role("ADMIN", "Administrator role with full access");
//             roleRepository.save(adminRole);
//             logger.info("Created ADMIN role");
//         }

//         // Create USER role
//         if (!roleRepository.existsByName("USER")) {
//             Role userRole = new Role("USER", "Standard user role");
//             roleRepository.save(userRole);
//             logger.info("Created USER role");
//         }
//     }

//     private void initializeUsers() {
//         // Create admin user
//         if (!userRepository.existsByUsername("admin")) {
//             User admin = new User();
//             admin.setUsername("admin");
//             admin.setEmail("admin@lcma.com");
//             admin.setPassword(passwordEncoder.encode("admin123"));
//             admin.setFirstName("Admin");
//             admin.setLastName("User");
//             admin.setEnabled(true);
//             admin.setAccountNonLocked(true);
//             admin.setAccountNonExpired(true);
//             admin.setCredentialsNonExpired(true);

//             Set<Role> adminRoles = new HashSet<>();
//             roleRepository.findByName("ADMIN").ifPresent(adminRoles::add);
//             roleRepository.findByName("USER").ifPresent(adminRoles::add);
//             admin.setRoles(adminRoles);

//             userRepository.save(admin);
//             logger.info("Created admin user with username: admin and password: admin123");
//         }

//         // Create regular user
//         if (!userRepository.existsByUsername("user")) {
//             User user = new User();
//             user.setUsername("user");
//             user.setEmail("user@lcma.com");
//             user.setPassword(passwordEncoder.encode("user123"));
//             user.setFirstName("Regular");
//             user.setLastName("User");
//             user.setEnabled(true);
//             user.setAccountNonLocked(true);
//             user.setAccountNonExpired(true);
//             user.setCredentialsNonExpired(true);

//             Set<Role> userRoles = new HashSet<>();
//             roleRepository.findByName("USER").ifPresent(userRoles::add);
//             user.setRoles(userRoles);

//             userRepository.save(user);
//             logger.info("Created regular user with username: user and password: user123");
//         }
//     }
// }


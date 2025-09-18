package com.skillstream.controller;

import com.skillstream.models.Course;
import com.skillstream.models.User;
import com.skillstream.repository.CourseRepository;
import com.skillstream.repository.UserRepository;
import com.skillstream.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1/favorites")
public class FavoriteController {

    private final AuthService authService;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    public FavoriteController(AuthService authService, CourseRepository courseRepository, UserRepository userRepository) {
        this.authService = authService;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
    }

    // Get current user's favorites
    @GetMapping
    public ResponseEntity<?> getFavorites(@RequestHeader("Authorization") String authHeader) {
        String token = AuthController.extractToken(authHeader);
        Optional<User> userOpt = authService.getUserByToken(token);

        if (userOpt.isEmpty())
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));

        User user = userOpt.get();
        List<String> favIds = user.getFavorites() != null ? user.getFavorites() : new ArrayList<>();
        List<Course> favCourses = courseRepository.findAllById(favIds);
        return ResponseEntity.ok(favCourses);
    }

    // Add favorite to current user
    @PostMapping("/{courseId}")
    public ResponseEntity<?> addFavorite(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable String courseId) {

        String token = AuthController.extractToken(authHeader);
        Optional<User> userOpt = authService.getUserByToken(token);

        if (userOpt.isEmpty())
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));

        User user = userOpt.get();

        Optional<Course> course = courseRepository.findById(courseId);
        if (course.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Course not found"));
        }

        List<String> favs = user.getFavorites();
        if (favs == null) favs = new ArrayList<>();
        if (!favs.contains(courseId)) {
            favs.add(courseId);
            user.setFavorites(favs);
            userRepository.save(user); // Save changes!
        }

        return ResponseEntity.ok(Map.of("favorites", user.getFavorites()));
    }

    // Remove favorite from current user
    @DeleteMapping("/{courseId}")
    public ResponseEntity<?> removeFavorite(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable String courseId) {

        String token = AuthController.extractToken(authHeader);
        Optional<User> userOpt = authService.getUserByToken(token);

        if (userOpt.isEmpty())
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));

        User user = userOpt.get();

        List<String> favs = user.getFavorites();
        if (favs != null && favs.remove(courseId)) {
            user.setFavorites(favs);
            userRepository.save(user); // Save removal!
        }

        return ResponseEntity.ok(Map.of("favorites", user.getFavorites()));
    }
}

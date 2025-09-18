package com.skillstream.service;

import com.skillstream.models.User;
import com.skillstream.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final Map<String, String> sessions = new HashMap<>(); // token -> username

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public boolean register(String username, String password) {
        if (userRepository.existsByUsername(username)) return false;
        User u = new User();
        u.setUsername(username);
        u.setPassword(password); // ⚠️ store hashed passwords in real apps
        u.setFavorites(new ArrayList<>()); // initialize empty favorites
        userRepository.save(u);
        return true;
    }

    public Optional<String> login(String username, String password) {
        return userRepository.findByUsername(username)
                .filter(u -> u.getPassword().equals(password))
                .map(u -> {
                    String token = UUID.randomUUID().toString();
                    sessions.put(token, u.getUsername());
                    return token;
                });
    }

    public boolean isValid(String token) {
        return token != null && sessions.containsKey(token);
    }

    public Optional<User> getUserByToken(String token) {
        String username = sessions.get(token);
        if (username == null) return Optional.empty();
        return userRepository.findByUsername(username);
    }

    public void logout(String token) {
        if (token != null) sessions.remove(token);
    }

    // --- Favorites ---
    public List<String> getFavorites(String token) {
        return getUserByToken(token)
                .map(User::getFavorites)
                .orElse(Collections.emptyList());
    }

    public List<String> addFavorite(String token, String courseId) {
        return getUserByToken(token).map(user -> {
            List<String> favs = user.getFavorites();
            if (!favs.contains(courseId)) {
                favs.add(courseId);
                userRepository.save(user);
            }
            return favs;
        }).orElse(Collections.emptyList());
    }

    public List<String> removeFavorite(String token, String courseId) {
        return getUserByToken(token).map(user -> {
            List<String> favs = user.getFavorites();
            favs.remove(courseId);
            userRepository.save(user);
            return favs;
        }).orElse(Collections.emptyList());
    }
}

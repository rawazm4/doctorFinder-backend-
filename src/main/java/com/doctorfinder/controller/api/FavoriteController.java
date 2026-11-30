package com.doctorfinder.controller.api;

import com.doctorfinder.model.Favorite;
import com.doctorfinder.model.User;
import com.doctorfinder.responses.FavoriteResponse;
import com.doctorfinder.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }
    @PreAuthorize("hasRole('PATIENT')")
    @GetMapping()
    public ResponseEntity<List<FavoriteResponse>> getFavorites() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) authentication.getPrincipal();
        return ResponseEntity.ok(favoriteService.getFavoritesByUserId(currentUser.getId()));
    }

    @PreAuthorize("hasRole('PATIENT')")
    @PostMapping("/{doctorId}")
    public ResponseEntity<String> addFavorite(@PathVariable Long doctorId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) authentication.getPrincipal();
        favoriteService.addFavorite(currentUser.getId(), doctorId);
        return ResponseEntity.ok("Favorite doctor added successfully.");
    }

    @PreAuthorize("hasRole('PATIENT')")
    @DeleteMapping("/{doctorId}")
    public ResponseEntity<String> removeFavorite(@PathVariable Long doctorId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) authentication.getPrincipal();
        favoriteService.removeFavorite(currentUser.getId(), doctorId);
        return ResponseEntity.ok("Favorite doctor removed successfully.");
    }
}
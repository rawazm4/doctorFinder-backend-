package com.doctorfinder.service;

import com.doctorfinder.model.Doctor;
import com.doctorfinder.model.Favorite;
import com.doctorfinder.model.User;
import com.doctorfinder.repository.DoctorRepository;
import com.doctorfinder.repository.FavoriteRepository;
import com.doctorfinder.repository.UserRepository;
import com.doctorfinder.responses.FavoriteResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;


    public FavoriteServiceImpl(FavoriteRepository favoriteRepository, UserRepository userRepository, DoctorRepository doctorRepository) {
        this.favoriteRepository = favoriteRepository;
        this.userRepository = userRepository;
        this.doctorRepository = doctorRepository;
    }

    @Override
    public List<FavoriteResponse> getFavoritesByUserId(Long userId) {
        return favoriteRepository.findByUserId(userId);
    }

    @Override
    public void addFavorite(Long userId, Long doctorId) {
        if(!favoriteRepository.existsByUserIdAndDoctorId(userId, doctorId)){
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
            Doctor doctor = doctorRepository.findById(doctorId)
                    .orElseThrow(() -> new IllegalArgumentException("Doctor not found with ID: " + doctorId));

            Favorite favorite = new Favorite();
            favorite.setUser(user);
            favorite.setDoctor(doctor);
            favoriteRepository.save(favorite);
        }
    }

    @Override
    @Transactional
    public void removeFavorite(Long userId, Long doctorId) {
        favoriteRepository.deleteByUserIdAndDoctorId(userId, doctorId);
    }
}

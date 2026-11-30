package com.doctorfinder.repository;

import com.doctorfinder.model.Favorite;
import com.doctorfinder.responses.FavoriteResponse;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface FavoriteRepository extends CrudRepository<Favorite, Long> {
    @Query("SELECT new com.doctorfinder.responses.FavoriteResponse(f.id, u.id, d.id, " +
            "CONCAT(du.firstName, ' ', du.lastName), d.specialization, d.practiceName) " +
            "FROM Favorite f " +
            "JOIN f.user u " +
            "JOIN f.doctor d " +
            "JOIN d.user du " +
            "WHERE u.id = :userId")
    List<FavoriteResponse> findByUserId(Long userId);
    boolean existsByUserIdAndDoctorId(Long userId, Long doctorId);
    void deleteByUserIdAndDoctorId(Long userId, Long doctorId);
 }

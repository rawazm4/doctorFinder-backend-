package com.doctorfinder.service;

import com.doctorfinder.model.Favorite;
import com.doctorfinder.responses.FavoriteResponse;

import java.util.List;

public interface FavoriteService {

    List<FavoriteResponse> getFavoritesByUserId(Long userId);

    void addFavorite(Long userId, Long doctorId);

    void removeFavorite(Long userId, Long doctorId);
}

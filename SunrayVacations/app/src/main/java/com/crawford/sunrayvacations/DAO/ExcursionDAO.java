package com.crawford.sunrayvacations.DAO;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.crawford.sunrayvacations.Entities.Excursion;

import java.util.List;

@Dao
public interface ExcursionDAO {

    @Insert
    void insert(Excursion excursion);

    @Update
    void update(Excursion excursion);

    @Delete
    void delete(Excursion excursion);

    @Query("SELECT * FROM excursions")
    List<Excursion> getAllExcursions();

    @Query("SELECT * FROM excursions WHERE excursionID = :id LIMIT 1")
    Excursion getExcursionById(int id);

    @Query("SELECT * FROM excursions WHERE vacationID = :vacationId")
    List<Excursion> getExcursionsForVacation(int vacationId);
}

package com.crawford.sunrayvacations.DAO;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.crawford.sunrayvacations.Entities.Vacation;

import java.util.List;

@Dao
public interface VacationDAO {

    @Insert
    void insert(Vacation vacation);

    @Update
    void update(Vacation vacation);

    @Delete
    void delete(Vacation vacation);

    @Query("SELECT * FROM vacations ORDER BY startDate ASC")
    List<Vacation> getAllVacations();

    @Query("SELECT * FROM vacations WHERE vacationID = :id LIMIT 1")
    Vacation getVacationById(int id);

    @Query("SELECT * FROM vacations WHERE userID = :userId")
    List<Vacation> getVacationsByUserID(int userId);
}
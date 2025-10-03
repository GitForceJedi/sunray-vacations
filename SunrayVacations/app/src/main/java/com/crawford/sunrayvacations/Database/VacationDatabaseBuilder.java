package com.crawford.sunrayvacations.Database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.crawford.sunrayvacations.DAO.UserDAO;
import com.crawford.sunrayvacations.DAO.VacationDAO;
import com.crawford.sunrayvacations.DAO.ExcursionDAO;
import com.crawford.sunrayvacations.Entities.Vacation;
import com.crawford.sunrayvacations.Entities.Excursion;
import com.crawford.sunrayvacations.Entities.User;


@Database(entities = {Vacation.class, Excursion.class, User.class}, version = 7, exportSchema = false)
public abstract class VacationDatabaseBuilder extends RoomDatabase {
    public abstract VacationDAO vacationDAO();
    public abstract ExcursionDAO excursionDAO();
    public abstract UserDAO userDAO();

    private static volatile VacationDatabaseBuilder INSTANCE;

    public static VacationDatabaseBuilder getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (VacationDatabaseBuilder.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(), VacationDatabaseBuilder.class, "sunray_database.db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}


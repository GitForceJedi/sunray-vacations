package com.crawford.sunrayvacations.Database;

import android.app.Application;

import com.crawford.sunrayvacations.DAO.ExcursionDAO;
import com.crawford.sunrayvacations.DAO.VacationDAO;
import com.crawford.sunrayvacations.DAO.UserDAO;
import com.crawford.sunrayvacations.Entities.Excursion;
import com.crawford.sunrayvacations.Entities.Vacation;
import com.crawford.sunrayvacations.Entities.User;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Repository {
    private final VacationDAO vacationDAO;
    private final ExcursionDAO excursionDAO;
    private final UserDAO userDAO;
    private final ExecutorService executorService;

    public Repository(Application application) {
        VacationDatabaseBuilder db = VacationDatabaseBuilder.getDatabase(application);
        vacationDAO = db.vacationDAO();
        excursionDAO = db.excursionDAO();
        userDAO = db.userDAO();
        executorService = Executors.newFixedThreadPool(4);
    }

    // Vacation operations
    public void insert(Vacation vacation) {
        executorService.execute(() -> vacationDAO.insert(vacation));
    }

    public void update(Vacation vacation) {
        executorService.execute(() -> vacationDAO.update(vacation));
    }

    public void delete(Vacation vacation) {
        executorService.execute(() -> {
            List<Excursion> excursions = excursionDAO.getExcursionsForVacation(vacation.getVacationID());
            if (excursions == null || excursions.isEmpty()) {
                vacationDAO.delete(vacation);
            } else {
                System.out.println("Vacation cannot be deleted: excursions are associated.");
            }
        });
    }

    public List<Vacation> getAllVacations() {
        return vacationDAO.getAllVacations();
    }

    public Vacation getVacationById(int id) {
        return vacationDAO.getVacationById(id);
    }
    public List<Vacation> getVacationsByUserID(int UserID) {
        return vacationDAO.getVacationsByUserID(UserID);
    }

    // Excursion operations
    public void insert(Excursion excursion) {
        executorService.execute(() -> excursionDAO.insert(excursion));
    }

    public void update(Excursion excursion) {
        executorService.execute(() -> excursionDAO.update(excursion));
    }

    public void delete(Excursion excursion) {
        executorService.execute(() -> excursionDAO.delete(excursion));
    }

    public List<Excursion> getAllExcursions() {
        return excursionDAO.getAllExcursions();
    }

    public Excursion getExcursionById(int id) {
        return excursionDAO.getExcursionById(id);
    }

    public List<Excursion> getExcursionsForVacation(int vacationId) {
        return excursionDAO.getExcursionsForVacation(vacationId);
    }

    // Login & Registration (User)
    public void insertUser(User user) {
        executorService.execute(() -> userDAO.insert(user));
    }

    public void updateUser(User user) {
        executorService.execute(() -> userDAO.update(user));
    }

    public void deleteUser(User user) {
        executorService.execute(() -> userDAO.delete(user));
    }

    public User getUserByUsername(String username) {
        return userDAO.getUserByUsername(username);
    }

    public User getUserById(int UserID) {
        return userDAO.getUserById(UserID);
    }
}

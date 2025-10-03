package com.crawford.sunrayvacations.Entities;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "excursions")
public class Excursion {

    @PrimaryKey(autoGenerate = true)
    private int excursionID;

    private int vacationID;
    private String title;
    private String startDate;
    private String endDate;

    @Ignore
    public Excursion(int vacationID, String title, String startDate, String endDate) {
        this.vacationID = vacationID;
        this.title = title;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public Excursion(int excursionID, int vacationID, String title, String startDate, String endDate) {
        this.excursionID = excursionID;
        this.vacationID = vacationID;
        this.title = title;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public int getExcursionID() {
        return excursionID;
    }

    public void setExcursionID(int excursionID) {
        this.excursionID = excursionID;
    }

    public int getVacationID() {
        return vacationID;
    }

    public void setVacationID(int vacationID) {
        this.vacationID = vacationID;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }
}

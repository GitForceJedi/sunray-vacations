package com.crawford.sunrayvacations.Utility;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.widget.Toast;

import com.crawford.sunrayvacations.Entities.Excursion;
import com.crawford.sunrayvacations.Entities.User;
import com.crawford.sunrayvacations.Entities.Vacation;
import com.crawford.sunrayvacations.Database.Repository;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

public class ReportUtils {

    public static void generateVacationCsv(Context context, int userId) {
        new Thread(() -> {
            Repository repository = new Repository((Application) context.getApplicationContext());
            List<Vacation> vacations = repository.getVacationsByUserID(userId);

            if (vacations == null || vacations.isEmpty()) {
                runToast(context, "No vacations found for user.");
                return;
            }

            StringBuilder csv = new StringBuilder();
            csv.append("Title,Hotel,Start Date,End Date,User ID\n");

            for (Vacation vacation : vacations) {
                csv.append(String.format("%s,%s,%s,%s,%d\n",
                        vacation.getTitle(),
                        vacation.getHotel(),
                        vacation.getStartDate(),
                        vacation.getEndDate(),
                        vacation.getUserID()
                ));
            }

            saveToDownloads(context, csv.toString(), "VacationCsv_"+ LocalDateTime.now().toString() + ".txt");
        }).start();
    }

    public static void generateVacationReport(Context context, int userId) {
        new Thread(() -> {
            Repository repository = new Repository((Application) context.getApplicationContext());
            List<Vacation> vacations = repository.getVacationsByUserID(userId);

            if (vacations == null || vacations.isEmpty()) {
                runToast(context, "No vacations found for user.");
                return;
            }

            int userID = getUserID(context);

            User user = repository.getUserById(userID);

            LocalDateTime dateTime = LocalDateTime.now();
            StringBuilder report = new StringBuilder();
            report.append("====== SUNRAY VACATIONS ======\n");
            report.append("====== Vacation Report for: " + user.getUsername() +" ======\n");
            report.append("====== Generated on "+ dateTime.toString() + " ======\n\n");


            for (Vacation vacation : vacations) {
                report.append("Vacation Title: ").append(vacation.getTitle()).append("\n");
                report.append("Hotel: ").append(vacation.getHotel()).append("\n");
                report.append("Start Date: ").append(vacation.getStartDate()).append("\n");
                report.append("End Date: ").append(vacation.getEndDate()).append("\n");
                report.append("User ID: ").append(vacation.getUserID()).append("\n");

                // Fetch and list excursions
                List<Excursion> excursions = repository.getExcursionsForVacation(vacation.getVacationID());
                if (excursions != null && !excursions.isEmpty()) {
                    report.append("  Excursions:\n");
                    for (Excursion excursion : excursions) {
                        report.append("    • ").append(excursion.getTitle())
                                .append(" (").append(excursion.getStartDate()).append(")\n");
                    }
                } else {
                    report.append("  No excursions.\n");
                }

                report.append("\n-----------------------------\n\n");
            }

            saveToDownloads(context, report.toString(), "VacationReport_"+ LocalDateTime.now().toString() + ".txt");
        }).start();
    }


    private static void saveToDownloads(Context context, String csvContent, String filename) {
        android.content.ContentValues values = new android.content.ContentValues();
        values.put(android.provider.MediaStore.Downloads.DISPLAY_NAME, filename);
        values.put(android.provider.MediaStore.Downloads.MIME_TYPE, "text/plain");
        values.put(android.provider.MediaStore.Downloads.IS_PENDING, 1);

        android.content.ContentResolver resolver = context.getContentResolver();
        Uri collection = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
        }
        android.net.Uri fileUri = resolver.insert(collection, values);

        if (fileUri != null) {
            try (java.io.OutputStream os = resolver.openOutputStream(fileUri)) {
                os.write(csvContent.getBytes());
                os.flush();
            } catch (IOException e) {
                e.printStackTrace();
                runToast(context, "Error writing to Downloads: " + e.getMessage());
                return;
            }

            values.clear();
            values.put(android.provider.MediaStore.Downloads.IS_PENDING, 0);
            resolver.update(fileUri, values, null, null);

            runToast(context, "Report saved to Downloads folder.");
        } else {
            runToast(context, "Failed to create file in Downloads.");
        }
    }

    private static final String PREFS_NAME = "UserPrefs";

    public static int getUserID(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getInt("loggedInUserID", -1); // null is default if not found
    }

    private static void runToast(Context context, String msg) {
        android.os.Handler handler = new android.os.Handler(context.getMainLooper());
        handler.post(() -> Toast.makeText(context, msg, Toast.LENGTH_LONG).show());
    }
}

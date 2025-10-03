package com.crawford.sunrayvacations.Adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.crawford.sunrayvacations.Entities.Vacation;
import com.crawford.sunrayvacations.R;

import java.util.ArrayList;
import java.util.List;

public class VacationAdapter extends RecyclerView.Adapter<VacationAdapter.VacationViewHolder> {

    private final LayoutInflater inflater;
    private List<Vacation> vacations = new ArrayList<>();
    private List<Vacation> fullList = new ArrayList<>();
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Vacation vacation);
    }

    public VacationAdapter(Context context, OnItemClickListener listener) {
        this.inflater = LayoutInflater.from(context);
        this.listener = listener;
    }

    public void setVacations(List<Vacation> vacations) {
        this.vacations = vacations;
        this.fullList = new ArrayList<>(vacations);
        notifyDataSetChanged();
    }

    public void filter(String text) {
        List<Vacation> filtered = new ArrayList<>();
        for (Vacation v : fullList) {
            if (v.getTitle().toLowerCase().contains(text.toLowerCase()) ||
                    v.getHotel().toLowerCase().contains(text.toLowerCase())) {
                filtered.add(v);
            }
        }
        this.vacations = filtered;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VacationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = inflater.inflate(R.layout.vacation_list_item, parent, false);
        return new VacationViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull VacationViewHolder holder, int position) {
        Vacation current = vacations.get(position);
        holder.titleView.setText(current.getTitle());
        holder.hotelView.setText(current.getHotel());
        holder.datesView.setText(current.getStartDate() + " - " + current.getEndDate());

        holder.itemView.setOnClickListener(v -> listener.onItemClick(current));

        holder.shareButton.setOnClickListener(v -> {
            String title = current.getTitle();
            String shareTitle = "Vacation Details: " + title;
            String shareText = "\nI'm going on vacation! You can join in the fun with Sunray Vacations! My vacation details are:\n" +
                    "\nVacation: " + title +
                    "\nHotel: " + current.getHotel() +
                    "\nStart Date: " + current.getStartDate() +
                    "\nEnd Date: " + current.getEndDate() +
                    "\n\n Book Now or Join me: https://sunrayvacations.com";

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TITLE, shareTitle);
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);

            v.getContext().startActivity(Intent.createChooser(shareIntent, "Share Vacation Details"));
        });
    }

    @Override
    public int getItemCount() {
        return vacations.size();
    }

    static class VacationViewHolder extends RecyclerView.ViewHolder {
        TextView titleView, hotelView, datesView;
        ImageButton shareButton;

        public VacationViewHolder(@NonNull View itemView) {
            super(itemView);
            titleView = itemView.findViewById(R.id.vacationTitle);
            hotelView = itemView.findViewById(R.id.vacationHotel);
            datesView = itemView.findViewById(R.id.vacationDates);
            shareButton = itemView.findViewById(R.id.shareButton);
        }
    }
}


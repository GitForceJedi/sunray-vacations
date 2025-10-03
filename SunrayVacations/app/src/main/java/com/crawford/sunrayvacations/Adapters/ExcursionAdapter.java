package com.crawford.sunrayvacations.Adapters;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.crawford.sunrayvacations.Activities.ExcursionDetails;
import com.crawford.sunrayvacations.Entities.Excursion;
import com.crawford.sunrayvacations.R;

import java.util.ArrayList;
import java.util.List;

public class ExcursionAdapter extends RecyclerView.Adapter<ExcursionAdapter.ExcursionViewHolder> {

    private List<Excursion> excursions = new ArrayList<>();

    public void setExcursions(List<Excursion> excursions) {
        this.excursions = excursions;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ExcursionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.excursion_list_item, parent, false);
        return new ExcursionViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ExcursionViewHolder holder, int position) {
        Excursion excursion = excursions.get(position);
        holder.excursionTitle.setText(excursion.getTitle());
        holder.datesView.setText(excursion.getStartDate() + " - " + excursion.getEndDate());
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), ExcursionDetails.class);
            intent.putExtra("excursionID", excursion.getExcursionID());
            intent.putExtra("vacationID", excursion.getVacationID());
            intent.putExtra("title", excursion.getTitle());
            intent.putExtra("start", excursion.getStartDate());
            intent.putExtra("end", excursion.getEndDate());
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return excursions.size();
    }

    static class ExcursionViewHolder extends RecyclerView.ViewHolder {
        TextView excursionTitle, datesView;

        public ExcursionViewHolder(@NonNull View itemView) {
            super(itemView);
            excursionTitle = itemView.findViewById(R.id.excursionTitle);
            datesView = itemView.findViewById(R.id.excursionDates);
        }
    }
}


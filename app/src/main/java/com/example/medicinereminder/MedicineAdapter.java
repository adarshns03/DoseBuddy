package com.example.medicinereminder;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class MedicineAdapter extends RecyclerView.Adapter<MedicineAdapter.MedicineViewHolder> {

    private List<Medicine> medicineList;
    private OnMedicineListener onMedicineListener;

    public interface OnMedicineListener {
        void onDeleteClick(int position);
        void onEditClick(int position);
    }

    public MedicineAdapter(List<Medicine> medicineList, OnMedicineListener onMedicineListener) {
        this.medicineList = medicineList;
        this.onMedicineListener = onMedicineListener;
    }

    @NonNull
    @Override
    public MedicineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.activity_item_medicine, parent, false);
        return new MedicineViewHolder(view, onMedicineListener);
    }

    @Override
    public void onBindViewHolder(@NonNull MedicineViewHolder holder, int position) {
        Medicine medicine = medicineList.get(position);
        holder.bind(medicine);
    }

    @Override
    public int getItemCount() {
        return medicineList.size();
    }

    public void updateData(List<Medicine> newMedicineList) {
        medicineList.clear();
        medicineList.addAll(newMedicineList);
        notifyDataSetChanged();
    }

    public Medicine getMedicineAt(int position) {
        return medicineList.get(position);
    }

    public static class MedicineViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        private TextView textViewMedicineName, textViewDosage, textViewTime, textViewFrequency;
        private ImageButton buttonEdit, buttonDelete;
        private OnMedicineListener onMedicineListener;

        public MedicineViewHolder(@NonNull View itemView, OnMedicineListener onMedicineListener) {
            super(itemView);
            this.onMedicineListener = onMedicineListener;

            // Initialize views
            textViewMedicineName = itemView.findViewById(R.id.textViewMedicineName);
            textViewDosage = itemView.findViewById(R.id.textViewDosage);
            textViewTime = itemView.findViewById(R.id.textViewTime);
            textViewFrequency = itemView.findViewById(R.id.textViewFrequency);
            buttonEdit = itemView.findViewById(R.id.buttonEdit);
            buttonDelete = itemView.findViewById(R.id.buttonDelete);

            // Set click listeners
            buttonEdit.setOnClickListener(this);
            buttonDelete.setOnClickListener(this);
        }

        public void bind(Medicine medicine) {
            textViewMedicineName.setText(medicine.getName());
            textViewDosage.setText(medicine.getDosage());

            // Format time (e.g., 09:30 AM)
            String time = String.format(Locale.getDefault(), "%02d:%02d",
                    medicine.getHour(), medicine.getMinute());
            textViewTime.setText(time);

            // Format frequency and days
            String frequencyInfo;
            if (medicine.getFrequency().equals("daily")) {
                frequencyInfo = "Daily";
            } else {
                // Show selected days for weekly frequency
                StringBuilder daysBuilder = new StringBuilder();
                for (String day : medicine.getDaysOfWeek()) {
                    if (daysBuilder.length() > 0) {
                        daysBuilder.append(", ");
                    }
                    daysBuilder.append(day.substring(0, 1).toUpperCase())
                            .append(day.substring(1));
                }
                frequencyInfo = "Weekly: " + daysBuilder.toString();
            }
            textViewFrequency.setText(frequencyInfo);
        }

        @Override
        public void onClick(View v) {
            int position = getAdapterPosition();
            if (position != RecyclerView.NO_POSITION) {
                if (v.getId() == R.id.buttonEdit) {
                    onMedicineListener.onEditClick(position);
                } else if (v.getId() == R.id.buttonDelete) {
                    onMedicineListener.onDeleteClick(position);
                }
            }
        }
    }
}
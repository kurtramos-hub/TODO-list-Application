package com.example.iptfinalproject;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    ArrayList<TransactionGroup> groups;
    OnTransactionActionListener listener;

    public interface OnTransactionActionListener {
        void onDelete(TransactionGroup group);
        void onEdit(TransactionGroup group);
    }

    public TransactionAdapter(ArrayList<TransactionGroup> groups, OnTransactionActionListener listener) {
        this.groups = groups;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TransactionGroup group = groups.get(position);

        holder.category.setText(group.getCategory());
        holder.date.setText(group.getDate());
        
        // Show as integer to match image "₱ 000"
        holder.amount.setText("₱ " + (int)group.getTotalAmount());

        // Set Icon
        holder.icon.setImageResource(getIconResource(group.getCategory()));

        // Set Color based on type
        if ("Income".equalsIgnoreCase(group.getType())) {
            holder.amount.setTextColor(Color.parseColor("#00D66B")); // Green
        } else {
            holder.amount.setTextColor(Color.parseColor("#FF4B3E")); // Red
        }

        holder.itemView.setOnClickListener(v -> listener.onEdit(group));
    }

    @Override
    public int getItemCount() { return groups.size(); }

    private int getIconResource(String category) {
        if (category == null) return R.drawable.ic_help;
        switch (category) {
            case "Transport": return R.drawable.ic_transport;
            case "Food": return R.drawable.ic_food;
            case "Entertainment": return R.drawable.ic_entertainment;
            case "Grocery": return R.drawable.ic_grocery;
            case "Electronics": return R.drawable.ic_electronics;
            case "Gifts": return R.drawable.ic_gifts;
            case "Clothing": return R.drawable.ic_clothing;
            case "Beauty": return R.drawable.ic_beauty;
            case "Medical": return R.drawable.ic_medical;
            case "Allowance": return R.drawable.ic_allowance;
            case "Salary": return R.drawable.ic_salary;
            case "Investment": return R.drawable.ic_investment;
            case "Bonus": return R.drawable.ic_bonus;
            case "Part-time": return R.drawable.ic_parttime;
            default: return R.drawable.ic_help;
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView icon;
        TextView category, date, amount;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.itemIcon);
            category = itemView.findViewById(R.id.itemCategory);
            date = itemView.findViewById(R.id.itemDate);
            amount = itemView.findViewById(R.id.itemAmount);
        }
    }
}
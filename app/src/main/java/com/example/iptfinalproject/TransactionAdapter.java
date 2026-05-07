package com.example.iptfinalproject;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

/**
 * Adapter for displaying transaction items in a list.
 */
public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    private final ArrayList<Transaction> transactions;
    private final OnTransactionActionListener listener;

    public interface OnTransactionActionListener {
        void onDelete(Transaction transaction);
        void onEdit(Transaction transaction);
    }

    public TransactionAdapter(ArrayList<Transaction> transactions, OnTransactionActionListener listener) {
        this.transactions = transactions;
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
        Transaction transaction = transactions.get(position);

        holder.category.setText(transaction.getCategory());
        
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM d, yyyy", Locale.getDefault());
        holder.date.setText(sdf.format(new Date(transaction.getTimestamp())));
        
        holder.amount.setText(String.format(Locale.getDefault(), "₱ %.2f", transaction.getAmount()));

        holder.icon.setImageResource(getIconResource(transaction.getCategory()));

        // Set amount color based on type (Income = Green, Expense = Red)
        if ("Income".equalsIgnoreCase(transaction.getType())) {
            holder.amount.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.pastel_green));
        } else {
            holder.amount.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.pastel_red));
        }

        holder.itemView.setOnClickListener(v -> listener.onEdit(transaction));
    }

    @Override
    public int getItemCount() { return transactions.size(); }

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
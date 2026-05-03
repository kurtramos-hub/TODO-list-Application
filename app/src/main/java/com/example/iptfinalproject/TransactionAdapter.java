package com.example.iptfinalproject;

import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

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
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.itemView.setBackgroundColor(0xFFFF0000);
        TransactionGroup group = groups.get(position);

        holder.transactionContainer.removeAllViews();

        if (!group.getTransactions().isEmpty()) {
            long timestamp = group.getTransactions().get(0).getTimestamp();
            SimpleDateFormat dateFormat = new SimpleDateFormat("M/dd   EEE", Locale.getDefault());
            holder.dateText.setText(dateFormat.format(new Date(timestamp)));
        }

        double incomeTotal = 0;
        double expenseTotal = 0;

        for (Transaction transaction : group.getTransactions()) {
            if ("Income".equals(transaction.getType())) {
                incomeTotal += transaction.getAmount();
            } else {
                expenseTotal += transaction.getAmount();
            }
        }

        holder.headerTotalText.setText("Income: ₱ " + incomeTotal + "   Expense: ₱ " + expenseTotal);

        for (Transaction transaction : group.getTransactions()) {
            LinearLayout row = new LinearLayout(holder.itemView.getContext());
            row.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(14, 12, 14, 12);
            row.setBackgroundColor(Color.BLACK);

            TextView icon = new TextView(holder.itemView.getContext());
            icon.setText(getIcon(transaction.getCategory()));
            icon.setTextColor(Color.WHITE);
            icon.setTextSize(22);
            icon.setGravity(Gravity.CENTER);

            row.addView(icon, new LinearLayout.LayoutParams(45, LinearLayout.LayoutParams.WRAP_CONTENT));

            TextView category = new TextView(holder.itemView.getContext());
            category.setText(transaction.getCategory() == null ? "Unknown" : transaction.getCategory());
            category.setTextColor(Color.WHITE);
            category.setTextSize(15);
            category.setTypeface(null, Typeface.BOLD);
            category.setPadding(12, 0, 0, 0);

            row.addView(category, new LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1
            ));

            TextView amount = new TextView(holder.itemView.getContext());
            amount.setText("₱ " + transaction.getAmount());
            amount.setTextSize(14);
            amount.setTypeface(null, Typeface.BOLD);

            if ("Income".equals(transaction.getType())) {
                amount.setTextColor(0xFF00D66B);
            } else {
                amount.setTextColor(0xFFFF4B3E);
            }

            row.addView(amount);

            holder.transactionContainer.addView(row);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEdit(group);
            }
        });
    }

    @Override
    public int getItemCount() {
        return groups == null ? 0 : groups.size();
    }

    private String getIcon(String category) {
        if (category == null) return "▣";

        switch (category) {
            case "Transport": return "▣";
            case "Food": return "🍔";
            case "Entertainment": return "🕶";
            case "Grocery": return "🛒";
            case "Electronics": return "▣";
            case "Gifts": return "🎁";
            case "Clothing": return "👕";
            case "Beauty": return "✂";
            case "Medical": return "▣";
            case "Allowance": return "💸";
            case "Salary": return "💼";
            case "Investment": return "💵";
            case "Bonus": return "💰";
            case "Part-time": return "💼";
            default: return "▣";
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView dateText, headerTotalText;
        LinearLayout transactionContainer;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            dateText = itemView.findViewById(R.id.dateText);
            headerTotalText = itemView.findViewById(R.id.headerTotalText);
            transactionContainer = itemView.findViewById(R.id.transactionContainer);
        }
    }
}
package com.example.iptfinalproject;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    ArrayList<TransactionGroup> groups;

    public TransactionAdapter(ArrayList<TransactionGroup> groups) {
        this.groups = groups;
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
        TransactionGroup group = groups.get(position);

        holder.transactionContainer.removeAllViews();

        double incomeTotal = 0;
        double expenseTotal = 0;

        for (Transaction transaction : group.getTransactions()) {
            if ("Income".equals(transaction.getType())) {
                incomeTotal += transaction.getAmount();
            } else {
                expenseTotal += transaction.getAmount();
            }
        }

        holder.headerTotalText.setText(
                "Income: ₱ " + incomeTotal + "   Expense: ₱ " + expenseTotal
        );

        for (Transaction transaction : group.getTransactions()) {

            LinearLayout row = new LinearLayout(holder.itemView.getContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            row.setPadding(14, 12, 14, 12);
            row.setBackgroundColor(Color.BLACK);

            TextView icon = new TextView(holder.itemView.getContext());
            icon.setText(getIcon(transaction.getCategory()));
            icon.setTextColor(Color.WHITE);
            icon.setTextSize(24);
            icon.setGravity(android.view.Gravity.CENTER);

            LinearLayout.LayoutParams iconParams =
                    new LinearLayout.LayoutParams(40, LinearLayout.LayoutParams.WRAP_CONTENT);
            row.addView(icon, iconParams);

            TextView category = new TextView(holder.itemView.getContext());
            category.setText(transaction.getCategory());
            category.setTextColor(Color.WHITE);
            category.setTextSize(15);
            category.setTypeface(null, android.graphics.Typeface.BOLD);
            category.setPadding(12, 0, 0, 0);

            LinearLayout.LayoutParams categoryParams =
                    new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
            row.addView(category, categoryParams);

            TextView amount = new TextView(holder.itemView.getContext());

            if ("Income".equals(transaction.getType())) {
                amount.setText("₱ " + transaction.getAmount());
                amount.setTextColor(0xFF00D66B);
            } else {
                amount.setText("₱ " + transaction.getAmount());
                amount.setTextColor(0xFFFF4B3E);
            }

            amount.setTextSize(14);
            amount.setTypeface(null, android.graphics.Typeface.BOLD);
            row.addView(amount);

            holder.transactionContainer.addView(row);
        }
    }

    @Override
    public int getItemCount() {
        return groups.size();
    }

    private String getIcon(String category) {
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
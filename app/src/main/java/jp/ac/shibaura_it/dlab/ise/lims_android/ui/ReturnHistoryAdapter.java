package jp.ac.shibaura_it.dlab.ise.lims_android.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import jp.ac.shibaura_it.dlab.ise.lims_android.R;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.ReturnResponse;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ReturnHistoryAdapter extends RecyclerView.Adapter<ReturnHistoryAdapter.ViewHolder> {
    public interface OnItemClickListener {
        void onItemClick(@NonNull ReturnResponse item);
    }

    private final LayoutInflater inflater;
    private final List<ReturnResponse> items = new ArrayList<>();
    private final OnItemClickListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault());

    public ReturnHistoryAdapter(@NonNull Context context, @NonNull OnItemClickListener listener) {
        this.inflater = LayoutInflater.from(context);
        this.listener = listener;
    }

    public void submitItems(@NonNull List<ReturnResponse> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = inflater.inflate(R.layout.item_history_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ReturnResponse item = items.get(position);
        Context context = holder.itemView.getContext();
        holder.tvAssetName.setText(getDisplayText(item.getAssetName()));
        holder.tvManagementNumber.setText(context.getString(
                R.string.history_card_management_number, getDisplayText(item.getManagementNumber())));
        holder.tvBorrower.setText(context.getString(
                R.string.history_card_borrower, getDisplayText(item.getBorrowerId())));
        String returnDate = item.getReturnedAt() == null ? "-" : dateFormat.format(item.getReturnedAt());
        holder.tvReturnDate.setText(context.getString(R.string.return_history_date, returnDate));
        holder.tvQuantity.setText(context.getString(R.string.return_history_quantity, item.getQuantity()));

        String note = item.getNote();
        if (note != null && !note.trim().isEmpty()) {
            holder.tvNote.setText("備考: " + note.trim());
            holder.tvNote.setVisibility(View.VISIBLE);
        } else {
            holder.tvNote.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    private String getDisplayText(String value) {
        return value != null && !value.trim().isEmpty() ? value : "-";
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvAssetName;
        private final TextView tvManagementNumber;
        private final TextView tvBorrower;
        private final TextView tvReturnDate;
        private final TextView tvQuantity;
        private final TextView tvNote;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAssetName = itemView.findViewById(R.id.tvHistoryCardAssetName);
            tvManagementNumber = itemView.findViewById(R.id.tvHistoryCardManagementNumber);
            tvBorrower = itemView.findViewById(R.id.tvHistoryCardBorrower);
            tvReturnDate = itemView.findViewById(R.id.tvHistoryCardDate);
            tvQuantity = itemView.findViewById(R.id.tvHistoryCardQuantity);
            tvNote = itemView.findViewById(R.id.tvHistoryCardNote);
        }
    }
}

package jp.ac.shibaura_it.dlab.ise.lims_android.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import jp.ac.shibaura_it.dlab.ise.lims_android.R;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.LendResponse;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

public class LendHistoryAdapter extends RecyclerView.Adapter<LendHistoryAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(@NonNull LendResponse item);
    }

    private final LayoutInflater inflater;
    private final List<LendResponse> items = new ArrayList<>();
    private final Function<LendResponse, String> assetNameLookup;
    private final OnItemClickListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault());

    public LendHistoryAdapter(@NonNull Context context, @NonNull Function<LendResponse, String> assetNameLookup,
                              @NonNull OnItemClickListener listener) {
        this.inflater = LayoutInflater.from(context);
        this.assetNameLookup = assetNameLookup;
        this.listener = listener;
    }

    public void submitItems(@NonNull List<LendResponse> newItems) {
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
        LendResponse item = items.get(position);
        Context context = holder.itemView.getContext();
        boolean returned = item.getReturned();

        holder.tvAssetName.setText(getDisplayText(assetNameLookup.apply(item)));
        holder.tvManagementNumber.setText(context.getString(
                R.string.history_card_management_number, getDisplayText(item.getManagementNumber())));
        holder.tvBorrower.setText(context.getString(
                R.string.history_card_borrower, getDisplayText(item.getBorrowerId())));
        String lendDate = item.getLentAt() == null ? "-" : dateFormat.format(item.getLentAt());
        holder.tvDate.setText(context.getString(R.string.lend_history_date, lendDate));
        holder.tvQuantity.setText(context.getString(R.string.lend_history_quantity, item.getQuantity()));
        holder.tvStatus.setVisibility(View.VISIBLE);
        holder.tvStatus.setText(returned ? "返却済み" : "貸出中");
        holder.tvStatus.setBackgroundResource(returned
                ? R.drawable.bg_lend_status_returned
                : R.drawable.bg_lend_status_active);
        holder.tvStatus.setTextColor(returned ? 0xFF424242 : 0xFF6D4C41);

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
        private final TextView tvDate;
        private final TextView tvQuantity;
        private final TextView tvStatus;
        private final TextView tvNote;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAssetName = itemView.findViewById(R.id.tvHistoryCardAssetName);
            tvManagementNumber = itemView.findViewById(R.id.tvHistoryCardManagementNumber);
            tvBorrower = itemView.findViewById(R.id.tvHistoryCardBorrower);
            tvDate = itemView.findViewById(R.id.tvHistoryCardDate);
            tvQuantity = itemView.findViewById(R.id.tvHistoryCardQuantity);
            tvStatus = itemView.findViewById(R.id.tvHistoryCardStatus);
            tvNote = itemView.findViewById(R.id.tvHistoryCardNote);
        }
    }
}

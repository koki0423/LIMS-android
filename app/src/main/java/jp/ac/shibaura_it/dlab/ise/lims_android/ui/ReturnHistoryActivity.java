package jp.ac.shibaura_it.dlab.ise.lims_android.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import jp.ac.shibaura_it.dlab.ise.lims_android.R;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.ReturnResponse;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.ReturningApiService;
import jp.ac.shibaura_it.dlab.ise.lims_android.util.ApiClientFactory;

import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReturnHistoryActivity extends AppCompatActivity {

    private RecyclerView historyRecyclerView;
    private TextView emptyView;
    private TextView summaryView;
    private ReturnHistoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_return_history);

        findViewById(R.id.btnBackReturnHistory).setOnClickListener(v -> finish());

        historyRecyclerView = findViewById(R.id.rvReturnHistory);
        emptyView = findViewById(R.id.tvReturnHistoryEmpty);
        summaryView = findViewById(R.id.tvReturnHistorySummary);
        adapter = new ReturnHistoryAdapter(this, this::openDetail);
        historyRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        historyRecyclerView.setAdapter(adapter);

        showLoadingState();
        fetchHistory();
    }

    private void fetchHistory() {
        final ReturningApiService service;
        try {
            service = ApiClientFactory.createService(this, ReturningApiService.class);
        } catch (IllegalStateException | IllegalArgumentException exception) {
            showErrorState(exception.getMessage());
            Toast.makeText(this, exception.getMessage(), Toast.LENGTH_SHORT).show();
            return;
        }

        service.getReturnHistory().enqueue(new Callback<List<ReturnResponse>>() {
            @Override
            public void onResponse(Call<List<ReturnResponse>> call, Response<List<ReturnResponse>> response) {
                if (!response.isSuccessful()) {
                    showErrorState("返却ログを取得できませんでした (" + response.code() + ")");
                    return;
                }

                List<ReturnResponse> items = response.body();
                renderHistory(items == null ? Collections.emptyList() : items, response.code());
            }

            @Override
            public void onFailure(Call<List<ReturnResponse>> call, Throwable t) {
                Log.e("ReturnHistory", "通信エラー", t);
                showErrorState("通信エラーが発生しました");
            }
        });
    }

    private void renderHistory(List<ReturnResponse> items, int responseCode) {
        adapter.submitItems(items);
        boolean isEmpty = items.isEmpty();
        summaryView.setText(items.size() + "件");
        historyRecyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        emptyView.setText(getString(R.string.history_empty_with_status, responseCode));
        emptyView.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
    }

    private void showLoadingState() {
        summaryView.setText("読み込み中...");
        historyRecyclerView.setVisibility(View.GONE);
        emptyView.setVisibility(View.GONE);
    }

    private void showErrorState(String message) {
        summaryView.setText("-");
        historyRecyclerView.setVisibility(View.GONE);
        emptyView.setText(message);
        emptyView.setVisibility(View.VISIBLE);
    }

    private void openDetail(ReturnResponse item) {
        String returnKey = item.getReturnKey();
        if (returnKey == null) {
            Toast.makeText(this, R.string.return_detail_missing_key, Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(this, ReturnDetailActivity.class);
        intent.putExtra(ReturnDetailActivity.EXTRA_RETURN_KEY, returnKey);
        startActivity(intent);
    }
}

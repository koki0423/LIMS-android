package jp.ac.shibaura_it.dlab.ise.lims_android.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import jp.ac.shibaura_it.dlab.ise.lims_android.R;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.ReturnResponse;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.ReturningApiService;
import jp.ac.shibaura_it.dlab.ise.lims_android.util.ApiClientFactory;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReturnDetailActivity extends AppCompatActivity {
    static final String EXTRA_RETURN_KEY = "RETURN_KEY";

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault());
    private TextView statusView;
    private View detailContent;
    private Call<ReturnResponse> detailCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_return_detail);

        statusView = findViewById(R.id.tvReturnDetailLoadStatus);
        detailContent = findViewById(R.id.returnDetailContent);
        findViewById(R.id.btnBackReturnDetail).setOnClickListener(v -> finish());

        String returnKey = getIntent().getStringExtra(EXTRA_RETURN_KEY);
        if (TextUtils.isEmpty(returnKey)) {
            statusView.setText(R.string.return_detail_missing_key);
            return;
        }

        fetchDetail(returnKey);
    }

    private void fetchDetail(String returnKey) {
        final ReturningApiService service;
        try {
            service = ApiClientFactory.createService(this, ReturningApiService.class);
        } catch (IllegalStateException | IllegalArgumentException exception) {
            statusView.setText(exception.getMessage());
            return;
        }

        detailCall = service.getReturnDetail(returnKey);
        detailCall.enqueue(new Callback<ReturnResponse>() {
            @Override
            public void onResponse(Call<ReturnResponse> call, Response<ReturnResponse> response) {
                if (!response.isSuccessful()) {
                    statusView.setText(getString(R.string.return_detail_load_error, response.code()));
                    return;
                }

                ReturnResponse item = response.body();
                if (item == null) {
                    statusView.setText(R.string.return_detail_empty);
                    return;
                }

                bindData(item);
                statusView.setVisibility(View.GONE);
                detailContent.setVisibility(View.VISIBLE);
            }

            @Override
            public void onFailure(Call<ReturnResponse> call, Throwable t) {
                if (!call.isCanceled()) {
                    Log.e("ReturnDetail", "通信エラー", t);
                    statusView.setText(R.string.return_detail_network_error);
                }
            }
        });
    }

    private void bindData(ReturnResponse item) {
        setText(R.id.tvReturnDetailAssetName, item.getAssetName());
        setText(R.id.tvReturnDetailManagementNumber, item.getManagementNumber());
        setText(R.id.tvReturnDetailBorrower, item.getBorrowerId());
        setText(R.id.tvReturnDetailLentAt, formatDate(item.getLentAt()));
        setText(R.id.tvReturnDetailReturnedAt, formatDate(item.getReturnedAt()));
        setText(R.id.tvReturnDetailQuantity, String.valueOf(item.getQuantity()));
        setText(R.id.tvReturnDetailProcessedBy, item.getProcessedById());
        setText(R.id.tvReturnDetailNote, item.getNote());
        setText(R.id.tvReturnDetailId, item.getReturnKey());
    }

    private String formatDate(Date date) {
        return date == null ? null : dateFormat.format(date);
    }

    private void setText(int viewId, String value) {
        TextView view = findViewById(viewId);
        view.setText(value == null || value.trim().isEmpty() ? "-" : value);
    }

    @Override
    protected void onDestroy() {
        if (detailCall != null) {
            detailCall.cancel();
        }
        super.onDestroy();
    }
}

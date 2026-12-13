package jp.ac.shibaura_it.dlab.ise.lims_android.network;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ReturningApiService {

    // 1. 管理番号から「貸出中」のデータを検索
    // 2件あれば管理番号だけでは返却対象を特定できない。
    @GET("lends?returned=false&limit=2")
    Call<List<LendResponse>> searchActiveLend(@Query("management_number") String managementNumber);

    // 2. 返却を実行
    // POST /return
    @POST("returns/key/{lend_key}")
    Call<Void> createReturn(
            @Path("lend_key") String lendKey,
            @Body CreateReturnRequest request
    );

    // 返却履歴一覧
    // GET /returns
    @GET("returns")
    Call<List<ReturnResponse>> getReturnHistory();

    @GET("returns/{return_key}")
    Call<ReturnResponse> getReturnDetail(@Path("return_key") String returnKey);
}

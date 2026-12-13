package jp.ac.shibaura_it.dlab.ise.lims_android.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;


import jp.ac.shibaura_it.dlab.ise.lims_android.R;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.AssetSetResponse;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.GenreApiService;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.GenreResponse;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.SearchApiService;
import jp.ac.shibaura_it.dlab.ise.lims_android.util.ApiClientFactory;
import jp.ac.shibaura_it.dlab.ise.lims_android.util.GenreCache;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SearchActivity extends HandheldActivity {
    private static final String ALL_GENRES_LABEL = "すべて";
    private static final String DEFAULT_PROMPT_MESSAGE = "管理番号または備品名を入力してください";

    enum SearchMode {
        MANAGEMENT_NUMBER,
        KEYWORD
    }

    private enum ScreenState {
        READY,
        SEARCHING
    }

    private static final class GenreOption {
        private final Long genreId;
        private final String label;

        private GenreOption(Long genreId, String label) {
            this.genreId = genreId;
            this.label = label;
        }

        private Long getGenreId() {
            return genreId;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private RadioGroup rgSearchTarget;
    private EditText etQuery;
    private View genreFilter;
    private Spinner spinnerGenre;
    private LinearLayout resultContainer;
    private TextView tvSearchSummary;
    private TextView tvInitStatus;
    private View initProgressContainer;
    private LinearLayout initErrorContainer;
    private TextView tvInitError;
    private Button btnRetryInit;
    private Button btnExec;
    private Button btnClear;
    private SearchMode currentMode = SearchMode.MANAGEMENT_NUMBER;
    private ScreenState screenState = ScreenState.READY;
    private final List<GenreOption> genreOptions = new ArrayList<>();
    private boolean isGenreLoading = false;
    private boolean isGenreAvailable = false;
    private boolean hasGenreLoadError = false;
    private String genreLoadErrorMessage = "";
    private boolean hasBlockingSetupError = false;
    private String blockingSetupErrorMessage = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN
                | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        rgSearchTarget = findViewById(R.id.rgSearchTarget);
        etQuery = findViewById(R.id.etSearchQuery);
        genreFilter = findViewById(R.id.layoutSearchGenreFilter);
        spinnerGenre = findViewById(R.id.spinnerGenre);
        resultContainer = findViewById(R.id.searchResultContainer);
        tvSearchSummary = findViewById(R.id.tvSearchSummary);
        tvInitStatus = findViewById(R.id.tvSearchInitStatus);
        initProgressContainer = findViewById(R.id.layoutSearchInitProgress);
        initErrorContainer = findViewById(R.id.layoutSearchInitError);
        tvInitError = findViewById(R.id.tvSearchInitError);
        btnRetryInit = findViewById(R.id.btnRetrySearchInit);
        btnExec = findViewById(R.id.btnExecSearch);
        btnClear = findViewById(R.id.btnClearSearch);

        setupSearchTarget();
        setupInput();
        updateSearchModeUi();
        updateActionButtons();

        findViewById(R.id.btnBackSearch).setOnClickListener(v -> finish());
        btnRetryInit.setOnClickListener(v -> initializeGenres(true));

        btnExec.setOnClickListener(v -> submitSearch());
        btnClear.setOnClickListener(v -> resetSearchForm());
        bindGenrePlaceholder();
        showReadyState(true);
        initializeGenres(false);
        etQuery.requestFocus();
    }

    private void setupSearchTarget() {
        rgSearchTarget.setOnCheckedChangeListener((group, checkedId) -> {
            currentMode = checkedId == R.id.rbSearchByKeyword
                    ? SearchMode.KEYWORD
                    : SearchMode.MANAGEMENT_NUMBER;
            updateSearchModeUi();
            renderHeaderState();
            updateFormEnabled();
            if (screenState == ScreenState.READY) {
                renderMessage(DEFAULT_PROMPT_MESSAGE);
            }
            updateActionButtons();
        });
    }

    private void setupInput() {
        etQuery.setOnEditorActionListener((v, actionId, event) -> {
            if (event != null) {
                int keyCode = event.getKeyCode();
                if (keyCode != KeyEvent.KEYCODE_ENTER && keyCode != KeyEvent.KEYCODE_NUMPAD_ENTER) {
                    return false;
                }
                if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
                    submitSearch();
                }
                return true;
            }
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                submitSearch();
                return true;
            }
            return false;
        });
        etQuery.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateActionButtons();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        spinnerGenre.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateActionButtons();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                updateActionButtons();
            }
        });
    }

    private void updateSearchModeUi() {
        boolean keywordMode = currentMode == SearchMode.KEYWORD;
        etQuery.setHint(keywordMode ? R.string.search_hint_keyword : R.string.search_hint_management_number);
        etQuery.setInputType(keywordMode ? InputType.TYPE_CLASS_TEXT
                : InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        genreFilter.setVisibility(keywordMode ? View.VISIBLE : View.GONE);
    }

    private void updateActionButtons() {
        boolean canInteract = screenState != ScreenState.SEARCHING && !hasBlockingSetupError;
        boolean hasQuery = !etQuery.getText().toString().trim().isEmpty();
        boolean hasGenreFilter = currentMode == SearchMode.KEYWORD && getSelectedGenreId() != null;
        boolean hasRenderedState = !"-".contentEquals(tvSearchSummary.getText());

        btnExec.setEnabled(canInteract && hasQuery);
        btnClear.setEnabled(canInteract && (hasQuery || hasGenreFilter || hasRenderedState));
        btnRetryInit.setEnabled(canInteract && hasGenreLoadError);
    }

    private void resetSearchForm() {
        etQuery.setText("");
        rgSearchTarget.check(R.id.rbSearchByManagementNumber);
        if (spinnerGenre.getAdapter() != null && spinnerGenre.getAdapter().getCount() > 0) {
            spinnerGenre.setSelection(0);
        }
        if (screenState == ScreenState.READY) {
            renderMessage(DEFAULT_PROMPT_MESSAGE);
        }
        updateActionButtons();
        etQuery.requestFocus();
    }

    private void submitSearch() {
        if (screenState != ScreenState.READY || hasBlockingSetupError) {
            return;
        }

        String query = etQuery.getText().toString().trim();
        if (query.isEmpty()) {
            Toast.makeText(this, DEFAULT_PROMPT_MESSAGE, Toast.LENGTH_SHORT).show();
            return;
        }

        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(etQuery.getWindowToken(), 0);
        performSearch(buildSearchQueryMap(currentMode, query, getSelectedGenreId()));
    }

    private void initializeGenres(boolean forceRefresh) {
        if (!forceRefresh && GenreCache.isInitialized()) {
            bindGenreOptions(GenreCache.getGenres());
            showGenreReadyState();
            return;
        }

        showInitializationLoading();

        final GenreApiService service;
        try {
            service = ApiClientFactory.createService(this, GenreApiService.class);
        } catch (IllegalStateException | IllegalArgumentException exception) {
            showBlockingSetupError(exception.getMessage());
            return;
        }

        service.getGenres().enqueue(new Callback<List<GenreResponse>>() {
            @Override
            public void onResponse(Call<List<GenreResponse>> call, Response<List<GenreResponse>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    showInitializationError("ジャンル一覧の取得に失敗しました (" + response.code() + ")");
                    return;
                }

                GenreCache.storeGenres(response.body());
                bindGenreOptions(response.body());
                showGenreReadyState();
            }

            @Override
            public void onFailure(Call<List<GenreResponse>> call, Throwable t) {
                showInitializationError("ジャンル一覧の取得に失敗しました");
            }
        });
    }

    private void bindGenrePlaceholder() {
        genreOptions.clear();
        genreOptions.add(new GenreOption(null, ALL_GENRES_LABEL));
        applyGenreAdapter();
        spinnerGenre.setSelection(0);
    }

    private void bindGenreOptions(List<GenreResponse> genres) {
        genreOptions.clear();
        genreOptions.add(new GenreOption(null, ALL_GENRES_LABEL));
        for (GenreResponse genre : genres) {
            if (genre == null || genre.isDisabled()) {
                continue;
            }
            String label = genre.getGenreName();
            if (label == null || label.trim().isEmpty()) {
                label = genre.getGenreCode();
            }
            if (label == null || label.trim().isEmpty()) {
                label = "ジャンル " + genre.getGenreId();
            }
            genreOptions.add(new GenreOption(genre.getGenreId(), label));
        }

        applyGenreAdapter();
        spinnerGenre.setSelection(0);
    }

    private void applyGenreAdapter() {
        ArrayAdapter<GenreOption> genreAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                genreOptions
        );
        genreAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGenre.setAdapter(genreAdapter);
    }

    private void performSearch(Map<String, String> queryMap) {
        showSearchingState();

        final SearchApiService service;
        try {
            service = ApiClientFactory.createService(this, SearchApiService.class);
        } catch (IllegalStateException | IllegalArgumentException exception) {
            showSearchError(exception.getMessage());
            return;
        }

        service.searchAssets(queryMap).enqueue(new Callback<List<AssetSetResponse>>() {
            @Override
            public void onResponse(Call<List<AssetSetResponse>> call, Response<List<AssetSetResponse>> response) {
                if (!response.isSuccessful()) {
                    showSearchError("検索失敗: " + response.code());
                    return;
                }

                List<AssetSetResponse> results = response.body() != null
                        ? response.body()
                        : new ArrayList<>();
                showReadyState(false);
                renderResults(results);

                if (currentMode == SearchMode.MANAGEMENT_NUMBER && results.size() == 1) {
                    openDetail(results.get(0));
                }
                updateActionButtons();
            }

            @Override
            public void onFailure(Call<List<AssetSetResponse>> call, Throwable t) {
                showSearchError("通信エラー: " + t.getMessage());
            }
        });
    }

    static Map<String, String> buildSearchQueryMap(SearchMode mode, String query, Long genreId) {
        Map<String, String> queryMap = new LinkedHashMap<>();
        if (mode == SearchMode.KEYWORD) {
            queryMap.put("q", query);
            if (genreId != null) {
                queryMap.put("genre_id", String.valueOf(genreId));
            }
        } else {
            queryMap.put("management_number", query);
        }
        return queryMap;
    }

    private void showInitializationLoading() {
        isGenreLoading = true;
        isGenreAvailable = false;
        hasGenreLoadError = false;
        genreLoadErrorMessage = "";
        hasBlockingSetupError = false;
        blockingSetupErrorMessage = "";
        renderHeaderState();
        updateFormEnabled();
        updateActionButtons();
    }

    private void showGenreReadyState() {
        isGenreLoading = false;
        isGenreAvailable = true;
        hasGenreLoadError = false;
        genreLoadErrorMessage = "";
        hasBlockingSetupError = false;
        blockingSetupErrorMessage = "";
        renderHeaderState();
        updateFormEnabled();
        updateActionButtons();
    }

    private void showReadyState(boolean showPromptMessage) {
        screenState = ScreenState.READY;
        renderHeaderState();
        updateFormEnabled();
        if (showPromptMessage) {
            renderMessage(DEFAULT_PROMPT_MESSAGE);
        }
        updateActionButtons();
    }

    private void showInitializationError(String message) {
        isGenreLoading = false;
        isGenreAvailable = false;
        hasGenreLoadError = true;
        genreLoadErrorMessage = message;
        hasBlockingSetupError = false;
        blockingSetupErrorMessage = "";
        bindGenrePlaceholder();
        renderHeaderState();
        updateFormEnabled();
        updateActionButtons();
    }

    private void showBlockingSetupError(String message) {
        isGenreLoading = false;
        isGenreAvailable = false;
        hasGenreLoadError = false;
        genreLoadErrorMessage = "";
        hasBlockingSetupError = true;
        blockingSetupErrorMessage = message;
        bindGenrePlaceholder();
        renderHeaderState();
        updateFormEnabled();
        updateActionButtons();
        renderMessage("API設定を確認してください");
    }

    private void showSearchingState() {
        screenState = ScreenState.SEARCHING;
        renderHeaderState();
        updateFormEnabled();
        renderMessage("検索中です");
        updateActionButtons();
    }

    private void showSearchError(String message) {
        showReadyState(false);
        renderMessage(message);
        updateActionButtons();
    }

    private void renderHeaderState() {
        if (screenState == ScreenState.SEARCHING) {
            initProgressContainer.setVisibility(View.VISIBLE);
            tvInitStatus.setText("検索中です");
            initErrorContainer.setVisibility(View.GONE);
            return;
        }

        if (isGenreLoading && currentMode == SearchMode.KEYWORD) {
            initProgressContainer.setVisibility(View.VISIBLE);
            tvInitStatus.setText("ジャンル一覧を取得しています");
            initErrorContainer.setVisibility(View.GONE);
            return;
        }

        initProgressContainer.setVisibility(View.GONE);
        if (hasBlockingSetupError) {
            initErrorContainer.setVisibility(View.VISIBLE);
            tvInitError.setText(blockingSetupErrorMessage);
            return;
        }
        if (hasGenreLoadError && currentMode == SearchMode.KEYWORD) {
            initErrorContainer.setVisibility(View.VISIBLE);
            tvInitError.setText(genreLoadErrorMessage + "\nジャンル指定なしで検索できます");
        } else {
            initErrorContainer.setVisibility(View.GONE);
        }
    }

    private void updateFormEnabled() {
        boolean enabled = screenState != ScreenState.SEARCHING && !hasBlockingSetupError;
        setRadioGroupEnabled(rgSearchTarget, enabled);
        etQuery.setEnabled(enabled);
        spinnerGenre.setEnabled(enabled && isGenreAvailable && currentMode == SearchMode.KEYWORD);
    }

    private void renderResults(List<AssetSetResponse> results) {
        resultContainer.removeAllViews();
        if (results.isEmpty()) {
            tvSearchSummary.setText("0件");
            addMessageView("該当する備品が見つかりませんでした");
            return;
        }

        tvSearchSummary.setText(results.size() + "件");
        for (AssetSetResponse item : results) {
            addCard(item);
        }
    }

    private void renderMessage(String message) {
        resultContainer.removeAllViews();
        tvSearchSummary.setText("-");
        addMessageView(message);
    }

    private void addMessageView(String message) {
        TextView tv = new TextView(this);
        tv.setText(message);
        tv.setBackgroundResource(R.drawable.bg_handheld_panel);
        int padding = getResources().getDimensionPixelSize(R.dimen.handheld_panel_padding);
        tv.setPadding(padding, padding, padding, padding);
        resultContainer.addView(tv);
    }

    private void setRadioGroupEnabled(RadioGroup radioGroup, boolean enabled) {
        radioGroup.setEnabled(enabled);
        for (int i = 0; i < radioGroup.getChildCount(); i++) {
            radioGroup.getChildAt(i).setEnabled(enabled);
        }
    }

    private Long getSelectedGenreId() {
        GenreOption selectedGenre = (GenreOption) spinnerGenre.getSelectedItem();
        return selectedGenre == null ? null : selectedGenre.getGenreId();
    }

    private String getGenre(AssetSetResponse item) {
        if (item == null || item.getMaster() == null) {
            return "";
        }
        String genreName = item.getMaster().getGenreName();
        if (genreName != null && !genreName.isEmpty()) {
            return genreName;
        }
        return GenreCache.findGenreNameById(item.getMaster().getGenreId());
    }

    private void addCard(AssetSetResponse item) {
        LayoutInflater inflater = LayoutInflater.from(this);
        View card = inflater.inflate(R.layout.item_asset_search, resultContainer, false);

        TextView tvName = card.findViewById(R.id.tvAssetName);
        TextView tvMng = card.findViewById(R.id.tvAssetMngNum);
        TextView tvLoc = card.findViewById(R.id.tvAssetLocation);
        TextView tvQty = card.findViewById(R.id.tvAssetQuantity);
        TextView tvGenre = card.findViewById(R.id.tvAssetGenre);

        tvName.setText("-");
        tvMng.setText("-");
        tvLoc.setText("-");
        tvQty.setText("-");
        tvGenre.setVisibility(View.GONE);

        if (item.getMaster() != null) {
            String assetName = item.getMaster().getName();
            if ((assetName == null || assetName.isEmpty()) && item.getAsset() != null) {
                assetName = item.getAsset().getName();
            }
            tvName.setText(assetName != null && !assetName.isEmpty() ? assetName : "-");
            String genreName = getGenre(item);
            if (genreName.isEmpty()) {
                tvGenre.setVisibility(View.GONE);
            } else {
                tvGenre.setVisibility(View.VISIBLE);
                tvGenre.setText(genreName);
            }
        }
        if (item.getAsset() != null) {
            tvMng.setText(item.getAsset().getManagementNumber() != null ? item.getAsset().getManagementNumber() : "-");
            tvLoc.setText(item.getAsset().getLocation() != null ? item.getAsset().getLocation() : "-");
            tvQty.setText(String.valueOf(item.getAsset().getQuantity()));
        }

        card.setOnClickListener(v -> openDetail(item));

        resultContainer.addView(card);
    }

    private void openDetail(AssetSetResponse item) {
        Intent intent = new Intent(SearchActivity.this, AssetDetailActivity.class);
        intent.putExtra("ASSET_DATA", item);
        startActivity(intent);
    }
}

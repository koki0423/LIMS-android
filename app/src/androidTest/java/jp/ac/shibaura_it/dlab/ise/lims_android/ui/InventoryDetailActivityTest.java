package jp.ac.shibaura_it.dlab.ise.lims_android.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.widget.GridLayout;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.Arrays;

import jp.ac.shibaura_it.dlab.ise.lims_android.R;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.AssetSetResponse;
import jp.ac.shibaura_it.dlab.ise.lims_android.network.AssetStatusResponse;

@RunWith(AndroidJUnit4.class)
public class InventoryDetailActivityTest {
    private final Gson gson = new Gson();

    private AssetSetResponse row(int statusId) {
        return gson.fromJson("{\"master\":{\"name\":\"テスト備品\",\"university_asset_number\":\"00123\","
                + "\"manufacturer\":\"テストメーカー\",\"model\":\"M-01\"},"
                + "\"asset\":{\"asset_id\":1,\"management_number\":\"EMB-20260101-00001\",\"quantity\":1,"
                + "\"serial\":\"SN-01\",\"status_id\":" + statusId + "}}", AssetSetResponse.class);
    }

    private static void assertVisibleText(Activity activity, int id, String expected) {
        TextView field = activity.findViewById(id);
        assertTrue(field.isShown());
        assertEquals(expected, field.getText().toString());
    }

    private static void assertHeading(Activity activity, int id, String title) {
        assertVisibleText(activity, id, title);
        TextView heading = activity.findViewById(id);
        TextView toggle = activity.findViewById(R.id.assetManagementToggle);
        assertEquals(toggle.getTextSize(), heading.getTextSize(), 0.01f);
        assertTrue(heading.getTypeface().isBold());
    }

    private ActivityScenario<InventoryDetailActivity> open(AssetSetResponse item) {
        AssetStatusResponse[] statuses = gson.fromJson("[{\"status_id\":1,\"status_name\":\"正常\"},"
                + "{\"status_id\":2,\"status_name\":\"故障\"},"
                + "{\"status_id\":4,\"status_name\":\"貸出中\"}]", AssetStatusResponse[].class);
        Intent intent = InventoryDetailActivity.intent(ApplicationProvider.getApplicationContext(),
                item, new ArrayList<>(Arrays.asList(statuses)));
        return ActivityScenario.launch(intent);
    }

    @Test
    public void openingAndClosingDetailsKeepsSelectionAndSavedStatusSeparate() {
        try (ActivityScenario<InventoryDetailActivity> scenario = open(row(1))) {
            scenario.onActivity(activity -> {
                View toggle = activity.findViewById(R.id.assetManagementToggle);
                View card = activity.findViewById(R.id.assetManagementCard);
                TextView current = activity.findViewById(R.id.inventoryCurrentStatus);
                GridLayout options = activity.findViewById(R.id.inventoryStatuses);
                MaterialButton broken = (MaterialButton) options.getChildAt(1);

                assertHeading(activity, R.id.assetEquipmentHeading, "基本情報");
                assertVisibleText(activity, R.id.assetManagementToggle, "詳細情報");
                assertHeading(activity, R.id.inventoryStatusHeading, "ステータス変更");
                assertEquals(View.GONE, card.getVisibility());
                assertVisibleText(activity, R.id.tvDetailName, "テスト備品");
                assertVisibleText(activity, R.id.tvDetailMngNum, "EMB-20260101-00001");
                assertVisibleText(activity, R.id.tvDetailUniversityAssetNumber, "00123");
                assertFalse(activity.findViewById(R.id.tvDetailManufacturer).isShown());
                assertFalse(activity.findViewById(R.id.tvDetailModel).isShown());
                assertTrue(current.isShown());
                assertEquals("正常", current.getText().toString());
                assertFalse(activity.findViewById(R.id.inventorySave).isEnabled());
                broken.performClick();
                toggle.performClick();
                assertTrue(card.isShown());
                assertVisibleText(activity, R.id.tvDetailManufacturer, "テストメーカー");
                assertVisibleText(activity, R.id.tvDetailModel, "M-01");
                assertVisibleText(activity, R.id.tvDetailSerial, "SN-01");
                toggle.performClick();
                assertEquals(View.GONE, card.getVisibility());
                assertTrue(broken.isChecked());
                assertTrue(activity.findViewById(R.id.inventorySave).isEnabled());
                assertEquals("正常", current.getText().toString());
                toggle.performClick();
            });
            scenario.recreate();
            scenario.onActivity(activity -> {
                assertTrue(activity.findViewById(R.id.assetManagementCard).isShown());
                GridLayout options = activity.findViewById(R.id.inventoryStatuses);
                assertTrue(((MaterialButton) options.getChildAt(1)).isChecked());
                assertTrue(activity.findViewById(R.id.inventorySave).isEnabled());
            });
        }

        try (ActivityScenario<InventoryDetailActivity> next = open(row(4))) {
            next.onActivity(activity -> {
                assertEquals(View.GONE, activity.findViewById(R.id.assetManagementCard).getVisibility());
                TextView current = activity.findViewById(R.id.inventoryCurrentStatus);
                assertTrue(current.isShown());
                assertEquals("貸出中", current.getText().toString());
                assertFalse(activity.findViewById(R.id.inventorySave).isEnabled());
            });
        }
    }

    @Test
    public void missingUniversityNumberIsShownWhileCollapsed() {
        AssetSetResponse item = gson.fromJson("{\"master\":{\"name\":\"テスト備品\"},"
                + "\"asset\":{\"asset_id\":2,\"management_number\":\"ABC-1\",\"quantity\":1,\"status_id\":1}}",
                AssetSetResponse.class);
        try (ActivityScenario<InventoryDetailActivity> scenario = open(item)) {
            scenario.onActivity(activity -> {
                assertEquals(View.GONE, activity.findViewById(R.id.assetManagementCard).getVisibility());
                assertVisibleText(activity, R.id.tvDetailMngNum, "ABC-1");
                assertVisibleText(activity, R.id.tvDetailUniversityAssetNumber, "登録なし");
            });
        }
    }

    @Test
    public void searchShowsBothCardsWithoutToggle() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), AssetDetailActivity.class)
                .putExtra("ASSET_DATA", row(1));
        try (ActivityScenario<AssetDetailActivity> scenario = ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                assertHeading(activity, R.id.assetEquipmentHeading, "基本情報");
                assertHeading(activity, R.id.assetManagementHeading, "詳細情報");
                assertVisibleText(activity, R.id.tvDetailMngNum, "EMB-20260101-00001");
                assertVisibleText(activity, R.id.tvDetailUniversityAssetNumber, "00123");
                assertVisibleText(activity, R.id.tvDetailManufacturer, "テストメーカー");
                assertVisibleText(activity, R.id.tvDetailModel, "M-01");
                assertTrue(activity.findViewById(R.id.assetManagementCard).isShown());
                assertEquals(View.GONE, activity.findViewById(R.id.assetManagementToggle).getVisibility());
            });
        }
    }
}

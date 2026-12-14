package jp.ac.shibaura_it.dlab.ise.lims_android.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.SystemClock;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.journeyapps.barcodescanner.DecoratedBarcodeView;

import jp.ac.shibaura_it.dlab.ise.lims_android.R;

public class InventoryActivity extends InventoryScanActivity {
    private DecoratedBarcodeView camera;
    private boolean requested;
    private String lastNumber = "";
    private long lastSeen;
    private final ActivityResultLauncher<String> permission = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), granted -> {
                if (!granted) showPermissionError();
                else if (isReading()) enableReader(true);
            });

    @Override
    protected int readerLayout() {
        return R.layout.inventory_camera;
    }

    @Override
    protected void setupReader() {
        camera = findViewById(R.id.inventoryCamera);
    }

    @Override
    protected void enableReader(boolean enabled) {
        if (!enabled) {
            camera.getBarcodeView().stopDecoding();
            camera.pause();
            return;
        }
        if (!getPackageManager().hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)) {
            showMessage(R.string.inventory_no_camera, true);
            return;
        }
        if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            if (requested) showPermissionError();
            else requestPermission();
            return;
        }
        if (requested) {
            requested = false;
            ready();
        }
        // 通信や候補選択の待ち時間を、ラベルが枠から外れた時間に含めない。
        lastSeen = SystemClock.elapsedRealtime();
        camera.resume();
        camera.decodeContinuous(result -> {
            String number = result.getText();
            long now = SystemClock.elapsedRealtime();
            // 詳細から戻ったときに、枠内に残った同じラベルで再遷移しない。
            boolean sameLabel = lastNumber.equals(number) && now - lastSeen < 1500;
            lastSeen = now;
            if (sameLabel || number == null) return;
            lastNumber = number;
            submit(number);
        });
    }

    private void requestPermission() {
        requested = true;
        permission.launch(Manifest.permission.CAMERA);
    }

    private void showPermissionError() {
        showMessage(R.string.inventory_permission, true);
        showRetry(this::requestPermission);
    }
}

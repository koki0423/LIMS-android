package jp.ac.shibaura_it.dlab.ise.lims_android.network;

import static org.junit.Assert.assertEquals;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.junit.Test;

import java.io.IOException;

import jp.ac.shibaura_it.dlab.ise.lims_android.util.ApiClientFactory;
import okhttp3.Request;
import okio.Buffer;

public class InventoryApiServiceTest {
    private final InventoryApiService service = ApiClientFactory.createService(
            "http://localhost/api/v2/", InventoryApiService.class);

    @Test
    public void loadsStatusMaster() {
        Request request = service.getStatuses().request();
        assertEquals("GET", request.method());
        assertEquals("/api/v2/asset-statuses", request.url().encodedPath());
    }

    @Test
    public void savesOnlyStatusAndOriginalValuesForTheSelectedRow() throws IOException {
        Request request = service.updateStatus(123, new UpdateAssetStatusRequest(2, 1, 8)).request();
        assertEquals("PUT", request.method());
        assertEquals("/api/v2/assets/123", request.url().encodedPath());
        Buffer body = new Buffer();
        request.body().writeTo(body);
        JsonObject json = new Gson().fromJson(body.readUtf8(), JsonObject.class);
        assertEquals(3, json.size());
        assertEquals(2, json.get("status_id").getAsInt());
        assertEquals(1, json.get("expected_status_id").getAsInt());
        assertEquals(8, json.get("expected_quantity").getAsInt());
    }
}

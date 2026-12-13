package jp.ac.shibaura_it.dlab.ise.lims_android.network;

import jp.ac.shibaura_it.dlab.ise.lims_android.util.ApiClientFactory;

import org.junit.Test;

import okhttp3.HttpUrl;

import static org.junit.Assert.assertEquals;

public class ReturningApiServiceTest {
    @Test
    public void activeLendLookupUsesTheServersReturnedFilter() {
        ReturningApiService service = ApiClientFactory.createService(
                "http://localhost/api/v2/", ReturningApiService.class);
        HttpUrl url = service.searchActiveLend("IT-001").request().url();

        assertEquals("/api/v2/lends", url.encodedPath());
        assertEquals("IT-001", url.queryParameter("management_number"));
        assertEquals("false", url.queryParameter("returned"));
        assertEquals("2", url.queryParameter("limit"));
    }

    @Test
    public void returnDetailUsesTheReturnsEndpoint() {
        ReturningApiService service = ApiClientFactory.createService(
                "http://localhost/api/v2/", ReturningApiService.class);

        assertEquals("/api/v2/returns/01JABCDE123456789012345678",
                service.getReturnDetail("01JABCDE123456789012345678").request().url().encodedPath());
        assertEquals("/api/v2/returns/42", service.getReturnDetail("42").request().url().encodedPath());
    }
}

package io.craftgate.adapter;

import io.craftgate.request.common.RequestOptions;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PaymentAdapterTest {

    private static final String CALLBACK_KEY = "merchantThreeDsCallbackKeySndbox";
    private static final String VALID_HASH = "1d3fa1e51fe7c350185c5a7f8c3ff513a991367b08c16a56f4ab9abeb738a1e1";

    private final PaymentAdapter adapter = new PaymentAdapter(RequestOptions.builder()
            .apiKey("api-key")
            .secretKey("secret-key")
            .baseUrl("https://sandbox-api.craftgate.io")
            .build());

    private static Map<String, String> params(String hash) {
        Map<String, String> params = new HashMap<>();
        if (hash != null) {
            params.put("hash", hash);
        }
        params.put("paymentId", "5");
        params.put("conversationData", "conversation-data");
        params.put("conversationId", "conversation-id");
        params.put("status", "SUCCESS");
        params.put("completeStatus", "WAITING");
        return params;
    }

    @Test
    void verifies_valid_3ds_callback_hash() {
        assertTrue(adapter.is3DSecureCallbackVerified(CALLBACK_KEY, params(VALID_HASH)));
    }

    @Test
    void rejects_invalid_3ds_callback_hash() {
        assertFalse(adapter.is3DSecureCallbackVerified(CALLBACK_KEY, params("1d3fa1e51fe7c350185c5a7f8c3ff513a991367b08c16a56f4ab9abeb738a1e2")));
        assertFalse(adapter.is3DSecureCallbackVerified(CALLBACK_KEY, params("")));
        assertFalse(adapter.is3DSecureCallbackVerified(CALLBACK_KEY, params(VALID_HASH.substring(1))));
        assertFalse(adapter.is3DSecureCallbackVerified(CALLBACK_KEY, params(VALID_HASH + "0")));
    }

    @Test
    void rejects_missing_3ds_callback_arguments() {
        assertFalse(adapter.is3DSecureCallbackVerified(CALLBACK_KEY, params(null)));
        assertFalse(adapter.is3DSecureCallbackVerified(null, params(VALID_HASH)));
        assertFalse(adapter.is3DSecureCallbackVerified(CALLBACK_KEY, null));
    }
}

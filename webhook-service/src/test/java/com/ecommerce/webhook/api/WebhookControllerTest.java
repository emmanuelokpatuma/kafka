package com.ecommerce.webhook.api;

import com.ecommerce.webhook.service.PaymentEventPublisher;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WebhookController.class)
class WebhookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PaymentEventPublisher publisher;

    @Test
    void shouldAcceptValidWebhook() throws Exception {
        mockMvc.perform(post("/api/webhooks/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  \"provider\": \"STRIPE\",
                                  \"providerEventId\": \"evt_test_1\",
                                  \"transactionId\": \"txn_test_1\",
                                  \"orderId\": \"order-10001\",
                                  \"status\": \"SUCCEEDED\",
                                  \"currency\": \"USD\",
                                  \"amount\": 1499,
                                  \"eventTimestamp\": \"2026-03-13T10:30:00Z\"
                                }
                                """))
                .andExpect(status().isAccepted());

        Mockito.verify(publisher, Mockito.times(1)).publish(Mockito.any());
    }
}

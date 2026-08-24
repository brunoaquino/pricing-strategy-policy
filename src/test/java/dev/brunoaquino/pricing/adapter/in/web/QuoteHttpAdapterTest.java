package dev.brunoaquino.pricing.adapter.in.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class QuoteHttpAdapterTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void checkoutThenGetThroughHttp() throws Exception {
        MvcResult created = mvc.perform(post("/v1/quotes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("DIRECT", "LOW", "LAUNCH10", 3)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.total").value(102.60))
                .andExpect(jsonPath("$.currency").value("BRL"))
                .andExpect(jsonPath("$.adjustments[0].policy").value("list-price"))
                .andReturn();

        JsonNode json = objectMapper.readTree(created.getResponse().getContentAsString());
        String id = json.get("id").asText();
        assertThat(created.getResponse().getHeader("Location")).contains(id);

        mvc.perform(get("/v1/quotes/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.customerId").value("cust-1"));
    }

    @Test
    void unknownCouponIs400() throws Exception {
        mvc.perform(post("/v1/quotes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("DIRECT", "LOW", "GHOST", 1)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Unknown coupon GHOST."));
    }

    @Test
    void unknownQuoteIs404() throws Exception {
        mvc.perform(get("/v1/quotes/00000000-0000-0000-0000-000000000000"))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidBodyIs400() throws Exception {
        mvc.perform(post("/v1/quotes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":\"\",\"items\":[]}"))
                .andExpect(status().isBadRequest());
    }

    private static String body(String channel, String risk, String coupon, int quantity) {
        return """
                {
                  "customerId": "cust-1",
                  "channel": "%s",
                  "riskBand": "%s",
                  "coupon": "%s",
                  "items": [
                    {"sku": "SKU-100", "quantity": %d, "unitPrice": 40.00, "currency": "BRL"}
                  ]
                }
                """.formatted(channel, risk, coupon, quantity);
    }
}

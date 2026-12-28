package dev.handbook.boot;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class InvoiceHttpIntegrationTest {
    @Autowired MockMvc mvc;

    @Test
    void createThenFetchInvoice() throws Exception {
        mvc.perform(post("/api/invoices")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":\"http-101\",\"amountMinor\":900}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value("INV-http-101"))
            .andExpect(jsonPath("$.amountMinor").value(900))
            .andExpect(jsonPath("$.status").value("ACCEPTED"));

        mvc.perform(get("/api/invoices/INV-http-101"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.amountMinor").value(900));
    }

    @Test
    void rejectsInvalidPayload() throws Exception {
        mvc.perform(post("/api/invoices")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":\"\",\"amountMinor\":0}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsDuplicateIdentifierAndMissingInvoice() throws Exception {
        String body = "{\"id\":\"http-duplicate\",\"amountMinor\":300}";
        mvc.perform(post("/api/invoices").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated());
        mvc.perform(post("/api/invoices").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isConflict());
        mvc.perform(get("/api/invoices/INV-does-not-exist"))
            .andExpect(status().isNotFound());
    }
}
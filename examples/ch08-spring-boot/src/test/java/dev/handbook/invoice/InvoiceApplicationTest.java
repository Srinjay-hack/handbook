package dev.handbook.invoice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class InvoiceApplicationTest {
    @Autowired MockMvc mvc;

    @Test void acceptsInvoice() throws Exception {
        mvc.perform(post("/api/invoices")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":\"INV-TEST-001\",\"amount\":100}"))
           .andExpect(status().isCreated())
           .andExpect(jsonPath("$.currency").value("INR"));
    }

    @Test void rejectsBlankId() throws Exception {
        mvc.perform(post("/api/invoices")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":\"\",\"amount\":100}"))
           .andExpect(status().isBadRequest());
    }

    @Test void duplicateInvoiceReturnsConflict() throws Exception {
        String body="{\"id\":\"INV-TEST-DUP\",\"amount\":100}";
        mvc.perform(post("/api/invoices").contentType(MediaType.APPLICATION_JSON)
                .content(body)).andExpect(status().isCreated());
        mvc.perform(post("/api/invoices").contentType(MediaType.APPLICATION_JSON)
                .content(body)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_INVOICE"));
    }
}

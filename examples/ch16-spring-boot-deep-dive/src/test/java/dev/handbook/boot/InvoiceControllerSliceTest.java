package dev.handbook.boot;

import dev.handbook.boot.api.InvoiceController;
import dev.handbook.boot.api.InvoiceResponse;
import dev.handbook.boot.application.InvoiceApplicationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InvoiceController.class)
class InvoiceControllerSliceTest {
    @Autowired MockMvc mvc;
    @MockitoBean InvoiceApplicationService service;

    @Test
    void controllerMapsValidJsonToServiceAndReturnsCreated() throws Exception {
        when(service.create(any())).thenReturn(new InvoiceResponse("INV-slice", 100, "ACCEPTED", 0));
        mvc.perform(post("/api/invoices")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":\"slice\",\"amountMinor\":100}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value("INV-slice"));
    }

    @Test
    void invalidJsonIsRejectedBeforeCallingService() throws Exception {
        mvc.perform(post("/api/invoices")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":\"\",\"amountMinor\":-10}"))
            .andExpect(status().isBadRequest());
    }
}
package dev.handbook.boot;

import dev.handbook.boot.config.InvoiceSettings;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class InvoiceSettingsTest {
    @Autowired InvoiceSettings settings;

    @Test
    void typedConfigurationIsBoundFromYaml() {
        assertEquals("INV-", settings.prefix());
    }
}
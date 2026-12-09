package br.com.edson.purchaseflowapi.controller;

import br.com.edson.purchaseflowapi.entity.PurchaseRequest;
import br.com.edson.purchaseflowapi.repository.PurchaseRequestRepository;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest
@AutoConfigureMockMvc
public
class PurchaseRequestControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PurchaseRequestRepository repository;

    @BeforeEach
    void setup() {
        repository.deleteAll();
        PurchaseRequest pR1 = new PurchaseRequest();
        pR1.setRequesterName("Edson Rodrigues");
        pR1.setAmount(new BigDecimal("3500.00"));
        pR1.setDescription("Compra de Tabletes");
        repository.save(pR1);

        PurchaseRequest pR2 = new PurchaseRequest();
        pR2.setRequesterName("Edson Rodrigues");
        pR2.setAmount(new BigDecimal("3500.00"));
        pR2.setDescription("Compra de Tabletes");
        repository.save(pR2);

    }

    @Test
    void shouldReturnPurchaseRequests() throws Exception {
        mockMvc.perform(get("/api/purchase-requests"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").value(Matchers.hasSize(2)));

    }
}

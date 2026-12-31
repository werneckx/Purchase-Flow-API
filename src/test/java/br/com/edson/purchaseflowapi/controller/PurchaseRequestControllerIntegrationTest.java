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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class PurchaseRequestControllerIntegrationTest {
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
        pR2.setAmount(new BigDecimal("5000.00"));
        pR2.setDescription("Compra de Notebooks");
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

    @Test
    void shouldCreatePurchaseRequest() throws Exception {
        mockMvc.perform(post("/api/purchase-requests")
                        .content("{\"requesterName\": \"Edson Rodrigues\",\"amount\": \"3500.00\",\"description\":\"Compra de Celular\"}")
                        .contentType("application/json"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.requesterName").value("Edson Rodrigues"))
                .andExpect(jsonPath("$.amount").value(3500.00))
                .andExpect(jsonPath("$.description").value("Compra de Celular"))
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void shouldPersistApprovedStatusAfterApprovalChainExecution() throws Exception {
        mockMvc.perform(post("/api/purchase-requests")
                        .content("{\"requesterName\": \"Edson Rodrigues\",\"amount\": \"60000.00\",\"description\":\"Compra de Servidores\"}")
                        .contentType("application/json"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        PurchaseRequest saved = repository.findAll().stream()
                .filter(req -> "Compra de Servidores".equals(req.getDescription()))
                .findFirst()
                .orElseThrow();

        mockMvc.perform(get("/api/purchase-requests/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void shouldCountPurchaseRequest() throws Exception {
        assertEquals(2, repository.count());
    }

    @Test
    void shouldReturnBadRequestWhenRequesterNameIsBlank() throws Exception {
        mockMvc.perform(post("/api/purchase-requests")
                        .content("{\"requesterName\": \"\",\"amount\": \"3500.00\",\"description\":\"Compra de Celular\"}")
                        .contentType("application/json"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.errors.requesterName").value("O campo de requesterName não pode estar em branco."))
                .andExpect(jsonPath("$.message").value("Dados enviados são inválidos."));
    }

    @Test
    void shouldReturnBadRequestWhenAmountIsInvalid() throws Exception {
        mockMvc.perform(post("/api/purchase-requests")
                        .content("{\"requesterName\": \"Edson Rodrigues\",\"amount\": \"\",\"description\":\"Compra de Celular\"}")
                        .contentType("application/json"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.errors.amount").value("O campo de amount não pode estar vazio."))
                .andExpect(jsonPath("$.message").value("Dados enviados são inválidos."));
    }

    @Test
    void shouldReturnBadRequestWhenDescriptionIsInvalid() throws Exception {
        mockMvc.perform(post("/api/purchase-requests")
                        .content("{\"requesterName\": \"Edson Rodrigues\",\"amount\": \"3500.00\",\"description\":\"\"}")
                        .contentType("application/json"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.errors.description").value("O campo de description não pode estar em branco."))
                .andExpect(jsonPath("$.message").value("Dados enviados são inválidos."));
    }

    @Test
    void shouldReturnBadRequestWhenAmountValueIsInvalid() throws Exception {
        mockMvc.perform(post("/api/purchase-requests")
                        .content("{\"requesterName\": \"Edson Rodrigues\",\"amount\": \"0.00\",\"description\":\"Compra de Celular\"}")
                        .contentType("application/json"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.errors.amount").value("Valor informado, mas menor que o mínimo permitido."))
                .andExpect(jsonPath("$.message").value("Dados enviados são inválidos."));
    }
}

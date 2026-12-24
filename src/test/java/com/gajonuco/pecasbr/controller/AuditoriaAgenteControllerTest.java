package com.gajonuco.pecasbr.controller;

import com.gajonuco.pecasbr.dto.PaginaAuditoriaDTO;
import com.gajonuco.pecasbr.security.JWTTokenUtil;
import com.gajonuco.pecasbr.security.MyWebApplicationSecurityConfig;
import com.gajonuco.pecasbr.service.AuditoriaAgenteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AuditoriaAgenteController.class)
@Import({MyWebApplicationSecurityConfig.class, JWTTokenUtil.class})
@TestPropertySource(properties = {
        "jwt.secret=valor-inerte-usado-somente-nos-testes-0123456789",
        "app.public-url=http://localhost:4222"
})
class AuditoriaAgenteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JWTTokenUtil jwtTokenUtil;

    @MockitoBean
    private AuditoriaAgenteService auditoria;

    @Test
    void devePermitirConsultaParaAdmin() throws Exception {
        when(auditoria.consultar(any(), any(), any(), any(), anyInt()))
                .thenReturn(new PaginaAuditoriaDTO(List.of(), 0, 0, 20));

        mockMvc.perform(get("/agente/auditoria")
                        .header("Authorization", jwtTokenUtil.generateToken("admin", "ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void naoDevePermitirVendedorClienteNemVisitante() throws Exception {
        for (String papel : List.of("VENDEDOR", "CLIENTE")) {
            mockMvc.perform(get("/agente/auditoria")
                            .header("Authorization", jwtTokenUtil.generateToken("alguem", papel)))
                    .andExpect(status().isForbidden());
        }
        mockMvc.perform(get("/agente/auditoria")).andExpect(status().isForbidden());
    }
}

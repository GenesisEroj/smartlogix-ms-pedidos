package com.smartlogix.pedidos.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartlogix.pedidos.model.Pedido;
import com.smartlogix.pedidos.service.PedidoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PedidoController.class)
@DisplayName("PedidoController - Pruebas de Integración Web")
class PedidoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PedidoService pedidoService;

    @Autowired
    private ObjectMapper objectMapper;

    private Pedido pedidoMock;

    @BeforeEach
    void setUp() {
        pedidoMock = Pedido.builder()
                .id(1L)
                .clienteId("cliente-001")
                .productoId("PROD-001")
                .cantidad(2)
                .total(1799.98)
                .estado("PENDIENTE")
                .fechaCreacion(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("POST /api/pedidos - debe crear pedido y retornar 201")
    void crearPedido_debeRetornar201() throws Exception {
        when(pedidoService.crearPedido(any(Pedido.class))).thenReturn(pedidoMock);

        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pedidoMock)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.clienteId").value("cliente-001"))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));

        verify(pedidoService, times(1)).crearPedido(any(Pedido.class));
    }

    @Test
    @DisplayName("GET /api/pedidos - debe retornar lista de pedidos con 200")
    void obtenerTodos_debeRetornar200ConLista() throws Exception {
        Pedido pedido2 = Pedido.builder()
                .id(2L).clienteId("cliente-002").productoId("PROD-002")
                .cantidad(1).total(29.99).estado("ENVIADO")
                .fechaCreacion(LocalDateTime.now()).build();

        when(pedidoService.obtenerTodos()).thenReturn(Arrays.asList(pedidoMock, pedido2));

        mockMvc.perform(get("/api/pedidos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].clienteId").value("cliente-001"))
                .andExpect(jsonPath("$[1].clienteId").value("cliente-002"));
    }

    @Test
    @DisplayName("GET /api/pedidos/{id} - debe retornar pedido por ID")
    void obtenerPorId_debeRetornarPedido() throws Exception {
        when(pedidoService.obtenerPorId(1L)).thenReturn(pedidoMock);

        mockMvc.perform(get("/api/pedidos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.clienteId").value("cliente-001"));
    }

    @Test
    @DisplayName("GET /api/pedidos/cliente/{clienteId} - debe retornar pedidos del cliente")
    void obtenerPorCliente_debeRetornarPedidosDelCliente() throws Exception {
        when(pedidoService.obtenerPorCliente("cliente-001")).thenReturn(List.of(pedidoMock));

        mockMvc.perform(get("/api/pedidos/cliente/cliente-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].clienteId").value("cliente-001"));
    }

    @Test
    @DisplayName("PUT /api/pedidos/{id}/estado - debe actualizar el estado del pedido")
    void actualizarEstado_debeRetornarPedidoActualizado() throws Exception {
        Pedido pedidoActualizado = Pedido.builder()
                .id(1L).clienteId("cliente-001").productoId("PROD-001")
                .cantidad(2).total(1799.98).estado("ENVIADO")
                .fechaCreacion(LocalDateTime.now()).build();

        when(pedidoService.actualizarEstado(eq(1L), eq("ENVIADO"))).thenReturn(pedidoActualizado);

        mockMvc.perform(put("/api/pedidos/1/estado")
                        .param("estado", "ENVIADO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ENVIADO"));
    }

    @Test
    @DisplayName("DELETE /api/pedidos/{id} - debe eliminar pedido y retornar 204")
    void eliminarPedido_debeRetornar204() throws Exception {
        doNothing().when(pedidoService).eliminarPedido(1L);

        mockMvc.perform(delete("/api/pedidos/1"))
                .andExpect(status().isNoContent());

        verify(pedidoService, times(1)).eliminarPedido(1L);
    }
}

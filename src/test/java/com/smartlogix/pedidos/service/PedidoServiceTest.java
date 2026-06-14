package com.smartlogix.pedidos.service;

import com.smartlogix.pedidos.model.Pedido;
import com.smartlogix.pedidos.repository.PedidoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PedidoService - Pruebas Unitarias")
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @InjectMocks
    private PedidoService pedidoService;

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

    // ─────────────────────────────────────────────────────────
    //  COMMAND: crearPedido (Factory Method Pattern)
    // ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("crearPedido - debe guardar y retornar el pedido creado")
    void crearPedido_debeGuardarYRetornarPedido() {
        when(pedidoRepository.save(any(Pedido.class))).thenReturn(pedidoMock);

        Pedido resultado = pedidoService.crearPedido(pedidoMock);

        assertNotNull(resultado);
        assertEquals("cliente-001", resultado.getClienteId());
        assertEquals("PROD-001", resultado.getProductoId());
        assertEquals("PENDIENTE", resultado.getEstado());
        verify(pedidoRepository, times(1)).save(pedidoMock);
    }

    // ─────────────────────────────────────────────────────────
    //  QUERY: obtenerTodos
    // ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("obtenerTodos - debe retornar lista con todos los pedidos")
    void obtenerTodos_debeRetornarListaDePedidos() {
        Pedido pedido2 = Pedido.builder()
                .id(2L).clienteId("cliente-002").productoId("PROD-002")
                .cantidad(1).total(29.99).estado("ENVIADO")
                .fechaCreacion(LocalDateTime.now()).build();

        when(pedidoRepository.findAll()).thenReturn(Arrays.asList(pedidoMock, pedido2));

        List<Pedido> resultado = pedidoService.obtenerTodos();

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        assertEquals("cliente-001", resultado.get(0).getClienteId());
        assertEquals("cliente-002", resultado.get(1).getClienteId());
        verify(pedidoRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("obtenerTodos - debe retornar lista vacía si no hay pedidos")
    void obtenerTodos_debeRetornarListaVacia() {
        when(pedidoRepository.findAll()).thenReturn(List.of());

        List<Pedido> resultado = pedidoService.obtenerTodos();

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
    }

    // ─────────────────────────────────────────────────────────
    //  QUERY: obtenerPorId
    // ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("obtenerPorId - debe retornar pedido cuando el ID existe")
    void obtenerPorId_debeRetornarPedidoCuandoExiste() {
        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedidoMock));

        Pedido resultado = pedidoService.obtenerPorId(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("cliente-001", resultado.getClienteId());
        verify(pedidoRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("obtenerPorId - debe lanzar excepción cuando el ID no existe")
    void obtenerPorId_debeLanzarExcepcionCuandoNoExiste() {
        when(pedidoRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> pedidoService.obtenerPorId(99L));

        assertTrue(ex.getMessage().contains("Pedido no encontrado"));
        verify(pedidoRepository, times(1)).findById(99L);
    }

    // ─────────────────────────────────────────────────────────
    //  QUERY: obtenerPorCliente
    // ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("obtenerPorCliente - debe retornar pedidos filtrados por clienteId")
    void obtenerPorCliente_debeRetornarPedidosDelCliente() {
        when(pedidoRepository.findByClienteId("cliente-001"))
                .thenReturn(List.of(pedidoMock));

        List<Pedido> resultado = pedidoService.obtenerPorCliente("cliente-001");

        assertEquals(1, resultado.size());
        assertEquals("cliente-001", resultado.get(0).getClienteId());
    }

    @Test
    @DisplayName("obtenerPorCliente - debe retornar lista vacía si el cliente no tiene pedidos")
    void obtenerPorCliente_debeRetornarListaVaciaSiNoHayPedidos() {
        when(pedidoRepository.findByClienteId("cliente-999")).thenReturn(List.of());

        List<Pedido> resultado = pedidoService.obtenerPorCliente("cliente-999");

        assertTrue(resultado.isEmpty());
    }

    // ─────────────────────────────────────────────────────────
    //  COMMAND: actualizarEstado (Strategy Pattern)
    // ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("actualizarEstado - debe cambiar el estado del pedido a ENVIADO")
    void actualizarEstado_debeCambiarEstadoAEnviado() {
        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedidoMock));
        when(pedidoRepository.save(any(Pedido.class))).thenReturn(pedidoMock);

        Pedido resultado = pedidoService.actualizarEstado(1L, "ENVIADO");

        assertEquals("ENVIADO", pedidoMock.getEstado());
        verify(pedidoRepository, times(1)).save(pedidoMock);
    }

    @Test
    @DisplayName("actualizarEstado - debe lanzar excepción si el pedido no existe")
    void actualizarEstado_debeLanzarExcepcionSiNoeExistePedido() {
        when(pedidoRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> pedidoService.actualizarEstado(99L, "ENTREGADO"));

        assertTrue(ex.getMessage().contains("Pedido no encontrado"));
    }

    @Test
    @DisplayName("actualizarEstado - debe cambiar el estado a ENTREGADO correctamente")
    void actualizarEstado_debeCambiarEstadoAEntregado() {
        pedidoMock.setEstado("ENVIADO");
        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedidoMock));
        when(pedidoRepository.save(any(Pedido.class))).thenReturn(pedidoMock);

        pedidoService.actualizarEstado(1L, "ENTREGADO");

        assertEquals("ENTREGADO", pedidoMock.getEstado());
    }

    // ─────────────────────────────────────────────────────────
    //  COMMAND: eliminarPedido
    // ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("eliminarPedido - debe invocar deleteById con el ID correcto")
    void eliminarPedido_debeInvocarDeleteById() {
        doNothing().when(pedidoRepository).deleteById(1L);

        assertDoesNotThrow(() -> pedidoService.eliminarPedido(1L));

        verify(pedidoRepository, times(1)).deleteById(1L);
    }
}

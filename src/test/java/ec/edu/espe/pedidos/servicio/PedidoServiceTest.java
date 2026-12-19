package ec.edu.espe.pedidos.servicio;

import ec.edu.espe.pedidos.modelo.Pedido;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Pruebas unitarias")
class PedidoServiceTest {

    private PedidoService pedidoService;

    @BeforeEach
    void setUp() {
        pedidoService = new PedidoService();
    }

    @Test
    @DisplayName("a) Aprobados >= 100")
    void filtraPedidosAprobadosConTotalMayorOIgualA100() {
        List<Long> idsEsperados = List.of(1L, 2L, 4L);

        Flux<Long> idsObtenidos = pedidoService.listarAprobados().map(Pedido::getId);

        StepVerifier.create(idsObtenidos.collectList())
                .assertNext(ids -> assertEquals(idsEsperados, ids))
                .verifyComplete();
    }

    @Test
    @DisplayName("b) Excluye pendiente")
    void excluyePedidoPendiente() {
        Long idPedidoPendiente = 5L;

        Flux<Pedido> aprobados = pedidoService.listarAprobados();

        StepVerifier.create(aprobados.collectList())
                .assertNext(lista -> {
                    assertFalse(lista.stream().anyMatch(p -> p.getId().equals(idPedidoPendiente)));
                    assertTrue(lista.stream().allMatch(p -> PedidoService.APROBADO.equals(p.getEstado())));
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("c) Ordena sin duplicar")
    void ordenaYEliminaClientesDuplicados() {
        List<String> clientesEsperados = List.of("ROSA QUITO", "SILVANA SOTO");

        List<String> clientesObtenidos = pedidoService.obtenerClientesAprobados();

        assertEquals(clientesEsperados, clientesObtenidos);
    }

    @Test
    @DisplayName("d) Id inexistente")
    void consultaIdentificadorInexistente() {
        Long idInexistente = 99L;

        Mono<Pedido> resultado = pedidoService.buscarPorId(idInexistente);

        StepVerifier.create(resultado)
                .expectNextCount(0)
                .verifyComplete();
    }
}

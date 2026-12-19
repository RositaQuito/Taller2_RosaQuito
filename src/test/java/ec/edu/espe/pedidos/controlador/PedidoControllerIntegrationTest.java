package ec.edu.espe.pedidos.controlador;

import ec.edu.espe.pedidos.modelo.Pedido;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@DisplayName("Pruebas de integracion")
class PedidoControllerIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    @DisplayName("GET aprobados 200")
    void obtenerAprobadosRespondeOk() {
        String uri = "/api/pedidos/aprobados";

        WebTestClient.ResponseSpec respuesta = webTestClient.get().uri(uri).exchange();

        respuesta.expectStatus().isOk()
                .expectBodyList(Pedido.class)
                .hasSize(3)
                .value(lista -> assertTrue(lista.stream()
                        .allMatch(p -> "APROBADO".equals(p.getEstado()) && p.getTotal() >= 100)));
    }

    @Test
    @DisplayName("GET id inexistente 404")
    void obtenerPedidoInexistenteRespondeNotFound() {
        Long idInexistente = 99L;

        WebTestClient.ResponseSpec respuesta = webTestClient.get()
                .uri("/api/pedidos/{id}", idInexistente)
                .exchange();

        respuesta.expectStatus().isNotFound();
    }
}

package ec.edu.espe.pedidos.controlador;

import ec.edu.espe.pedidos.modelo.Pedido;
import ec.edu.espe.pedidos.servicio.PedidoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public Flux<Pedido> listarTodos() {
        return pedidoService.listarTodos();
    }

    @GetMapping("/aprobados")
    public Flux<Pedido> listarAprobados() {
        return pedidoService.listarAprobados();
    }

    @GetMapping("/{id}")
    public Mono<Pedido> buscarPorId(@PathVariable Long id) {
        return pedidoService.buscarPorId(id)
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Pedido con id " + id + " no encontrado")));
    }

    @GetMapping(value = "/eventos", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> emitirEventos() {
        return pedidoService.emitirEventos();
    }
}

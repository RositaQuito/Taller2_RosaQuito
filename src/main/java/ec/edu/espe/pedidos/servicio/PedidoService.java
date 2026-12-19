package ec.edu.espe.pedidos.servicio;

import ec.edu.espe.pedidos.modelo.Pedido;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

@Service
public class PedidoService {

    public static final String APROBADO = "APROBADO";
    public static final String PENDIENTE = "PENDIENTE";

    private final List<Pedido> pedidos = List.of(
            new Pedido(1L, "Silvana Soto", 150.0, APROBADO),
            new Pedido(2L, "Rosa Quito", 100.0, APROBADO),
            new Pedido(3L, "Maria Perez", 85.5, PENDIENTE),
            new Pedido(4L, "Silvana Soto", 220.0, APROBADO),
            new Pedido(5L, "Melani Torres", 300.0, PENDIENTE),
            new Pedido(6L, "Rosa Quito", 60.0, PENDIENTE)
    );

    private final Predicate<Pedido> esAprobadoConTotalMayorOIgualA100 =
            pedido -> APROBADO.equals(pedido.getEstado()) && pedido.getTotal() >= 100;

    private final Function<Pedido, String> clienteEnMayusculas =
            pedido -> pedido.getCliente().toUpperCase();

    private final Consumer<Pedido> mostrarResumen =
            pedido -> System.out.println("Pedido " + pedido.getId() + " | " + pedido.getCliente()
                    + " | $" + pedido.getTotal() + " | " + pedido.getEstado());

    private final Supplier<String> mensajeEstado =
            () -> "Servicio de pedidos activo con " + pedidos.size() + " pedidos en memoria";

    public Flux<Pedido> listarTodos() {
        return Flux.fromIterable(pedidos);
    }

    public Flux<Pedido> listarAprobados() {
        return Flux.fromIterable(pedidos)
                .filter(esAprobadoConTotalMayorOIgualA100);
    }

    public Mono<Pedido> buscarPorId(Long id) {
        return Flux.fromIterable(pedidos)
                .filter(pedido -> pedido.getId().equals(id))
                .next();
    }

    public Flux<String> emitirEventos() {
        return Flux.fromIterable(pedidos)
                .map(pedido -> "Pedido " + pedido.getId() + " | " + clienteEnMayusculas.apply(pedido)
                        + " | $" + pedido.getTotal() + " | " + pedido.getEstado())
                .delayElements(Duration.ofSeconds(1));
    }

    public List<String> obtenerClientesAprobados() {
        return pedidos.stream()
                .filter(esAprobadoConTotalMayorOIgualA100)
                .map(clienteEnMayusculas)
                .distinct()
                .sorted()
                .toList();
    }

    public String obtenerMensajeEstado() {
        return mensajeEstado.get();
    }

    @EventListener(ApplicationReadyEvent.class)
    public void mostrarResumenEnConsola() {
        System.out.println(obtenerMensajeEstado());
        pedidos.forEach(mostrarResumen);
        System.out.println("Clientes aprobados con total >= 100: " + obtenerClientesAprobados());
    }
}

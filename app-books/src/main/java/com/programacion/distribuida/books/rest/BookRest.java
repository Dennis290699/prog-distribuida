package com.programacion.distribuida.books.rest;

import com.programacion.distribuida.books.dtos.BookDto;
import com.programacion.distribuida.books.services.interfaces.BookService;
import io.smallrye.stork.Stork;
import io.smallrye.stork.api.Service;
import io.smallrye.stork.api.ServiceInstance;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.Getter;

import java.util.List;
import java.util.Map;

@Path("/books")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BookRest {
    final BookService bookService;

    @Inject
    public BookRest(BookService bookService) {
        this.bookService = bookService;
    }

    @GET
    public List<BookDto> findAll(){
        return bookService.findAll();
    }

    @GET
    @Path("/{isbn}")
    public Response getById(@PathParam("isbn") String isbn) {
        return bookService.findByOptional(isbn)
                .map(Response::ok)
                .orElse(Response.status(Response.Status.NOT_FOUND))
                .build();
    }

    @GET
    @Path("/test")
    public String test() {
        Stork stork = Stork.getInstance();
        Map<String, Service> services = stork.getServices();

        services.forEach((name, service) -> {
            System.out.println("-------------------------------");
            System.out.println("Service Name: " + name);

            service.getInstances()
                    .subscribe()
                    .with(
                            instances -> {
                                for (ServiceInstance instance : instances) {
                                    System.out.println("Instance: " + instance.getHost() + ":" + instance.getPort());
                                }
                            },
                            failure -> System.err.println("Error obteniendo instancias para " + name + ": " + failure.getMessage())
                    );
        });

        Service service = stork.getService("authors-api");
        List<ServiceInstance> instancias = service.getInstances().await().indefinitely();

        if (instancias.isEmpty()) {
            System.out.println("No hay instancias disponibles para authors-api");
        } else {
            ServiceInstance seleccionada = service.getLoadBalancer().selectServiceInstance(instancias);
            var ser = "Selected instance: %s:%d".formatted(
                    seleccionada.getHost(),
                    seleccionada.getPort()
            );
            System.out.println(ser);
        }
        return "OK";
    }
}

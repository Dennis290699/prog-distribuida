package com.programacion.distribuida.customers.rest;

import com.programacion.distribuida.customers.dtos.CustomerDto;
import com.programacion.distribuida.customers.services.interfaces.CustomerService;
import io.smallrye.stork.Stork;
import io.smallrye.stork.api.Service;
import io.smallrye.stork.api.ServiceInstance;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;

@Path("/customers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CustomerRest {

    private final CustomerService customerService;

    @Inject
    public CustomerRest(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GET
    public List<CustomerDto> findAll() {
        return customerService.findAll();
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Long id) {
        return customerService.findById(id)
                .map(Response::ok)
                .orElse(Response.status(Response.Status.NOT_FOUND))
                .build();
    }

    @POST
    public Response create(CustomerDto customerDto) {
        CustomerDto created = customerService.create(customerDto);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Long id, CustomerDto customerDto) {
        return customerService.update(id, customerDto)
                .map(Response::ok)
                .orElse(Response.status(Response.Status.NOT_FOUND))
                .build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        if (customerService.delete(id)) {
            return Response.noContent().build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }

    @GET
    @Path("/test")
    @Produces(MediaType.TEXT_PLAIN)
    public String testStork() {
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

        Service service = stork.getService("books-api");
        List<ServiceInstance> instancias = service.getInstances().await().indefinitely();

        if (instancias.isEmpty()) {
            System.out.println("No hay instancias disponibles para books-api");
            return "No hay instancias disponibles para books-api";
        } else {
            ServiceInstance seleccionada = service.getLoadBalancer().selectServiceInstance(instancias);
            var selected = "Selected instance: %s:%d".formatted(
                    seleccionada.getHost(),
                    seleccionada.getPort()
            );
            System.out.println(selected);
            return selected;
        }
    }
}

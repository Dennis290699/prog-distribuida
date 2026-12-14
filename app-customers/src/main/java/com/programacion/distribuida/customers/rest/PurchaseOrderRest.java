package com.programacion.distribuida.customers.rest;

import com.programacion.distribuida.customers.dtos.PurchaseOrderDto;
import com.programacion.distribuida.customers.services.interfaces.PurchaseOrderService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/orders")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PurchaseOrderRest {

    private final PurchaseOrderService purchaseOrderService;

    @Inject
    public PurchaseOrderRest(PurchaseOrderService purchaseOrderService) {
        this.purchaseOrderService = purchaseOrderService;
    }

    @GET
    public List<PurchaseOrderDto> findAll() {
        return purchaseOrderService.findAll();
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Long id) {
        return purchaseOrderService.findById(id)
                .map(Response::ok)
                .orElse(Response.status(Response.Status.NOT_FOUND))
                .build();
    }

    @GET
    @Path("/customer/{customerId}")
    public List<PurchaseOrderDto> findByCustomer(@PathParam("customerId") Long customerId) {
        return purchaseOrderService.findByCustomerId(customerId);
    }

    @POST
    public Response create(PurchaseOrderDto orderDto) {
        PurchaseOrderDto created = purchaseOrderService.create(orderDto);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Long id, PurchaseOrderDto orderDto) {
        return purchaseOrderService.update(id, orderDto)
                .map(Response::ok)
                .orElse(Response.status(Response.Status.NOT_FOUND))
                .build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        if (purchaseOrderService.delete(id)) {
            return Response.noContent().build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }
}

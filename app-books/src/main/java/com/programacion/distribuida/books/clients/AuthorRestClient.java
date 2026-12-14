package com.programacion.distribuida.books.clients;

import com.programacion.distribuida.books.dtos.AuthorDto;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import java.util.List;

@Path("/authors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RegisterRestClient(baseUri = "stork://authors-api")
public interface AuthorRestClient {

//    @GET
//    List<AuthorDto> getAll();

//    @GET
//    @Path("/{id}")
//    AuthorDto getById(@PathParam("id") Integer id);

    @GET
    @Path("/buscar/{isbn}")
    List<AuthorDto> findByBook(@PathParam("isbn") String isbn);
}
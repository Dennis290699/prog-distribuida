package com.programacion.distribuida.authors.rest;

import com.programacion.distribuida.authors.db.Author;
import com.programacion.distribuida.authors.repo.AuthorRepository;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.List;

@Path("/authors")
@Produces(MediaType.APPLICATION_JSON)
public class AuthorRest {

    public record AuthorResponse(Integer id, String name, Integer port) {}

    @Inject
    @ConfigProperty(name = "quarkus.http.port", defaultValue = "8080")
    Integer serverPort;

    @Inject
    AuthorRepository authorRepository;

    private AuthorResponse toResponse(Author author) {
        return new AuthorResponse(
                author.getId(),
                author.getName() + " (Port: " + serverPort + ")",
                serverPort
        );
    }

    @GET
    public List<AuthorResponse> getAllAuthors() {
        return authorRepository.listAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @GET
    @Path("/{id}")
    public Response getAuthorById(@PathParam("id") Integer id) {
        return authorRepository.findByIdOptional(id)
                .map(this::toResponse)
                .map(resp -> Response.ok(resp).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @GET
    @Path("/buscar/{isbn}")
    public List<AuthorResponse> getAuthorsByBook(@PathParam("isbn") String isbn) {
        return authorRepository.findByBook(isbn).stream()
                .map(this::toResponse)
                .toList();
    }
}
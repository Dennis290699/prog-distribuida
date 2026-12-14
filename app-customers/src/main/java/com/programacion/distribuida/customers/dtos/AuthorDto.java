package com.programacion.distribuida.customers.dtos;

import lombok.*;

@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthorDto {
    private Integer id;
    private Integer version;
    private String name;
    private Integer port;
}

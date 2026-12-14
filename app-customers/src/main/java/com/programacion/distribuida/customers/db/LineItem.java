package com.programacion.distribuida.customers.db;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "line_items")
@Getter
@Setter
@ToString
public class LineItem {

    @EmbeddedId
    private LineItemId id;

    @Column(name = "book_isbn", nullable = false)
    private String bookIsbn;

    private Integer quantity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", insertable = false, updatable = false)
    @ToString.Exclude
    private PurchaseOrder purchaseOrder;
}

package com.programacion.distribuida.customers.services.impl;

import com.programacion.distribuida.customers.clients.BookRestClient;
import com.programacion.distribuida.customers.db.Customer;
import com.programacion.distribuida.customers.db.LineItem;
import com.programacion.distribuida.customers.db.LineItemId;
import com.programacion.distribuida.customers.db.PurchaseOrder;
import com.programacion.distribuida.customers.dtos.BookDto;
import com.programacion.distribuida.customers.dtos.LineItemDto;
import com.programacion.distribuida.customers.dtos.PurchaseOrderDto;
import com.programacion.distribuida.customers.repo.CustomerRepository;
import com.programacion.distribuida.customers.repo.LineItemRepository;
import com.programacion.distribuida.customers.repo.PurchaseOrderRepository;
import com.programacion.distribuida.customers.services.interfaces.PurchaseOrderService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
@Transactional
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final CustomerRepository customerRepository;
    private final LineItemRepository lineItemRepository;
    private final BookRestClient bookRestClient;

    @Inject
    public PurchaseOrderServiceImpl(
            PurchaseOrderRepository purchaseOrderRepository,
            CustomerRepository customerRepository,
            LineItemRepository lineItemRepository,
            @RestClient BookRestClient bookRestClient
    ) {
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.customerRepository = customerRepository;
        this.lineItemRepository = lineItemRepository;
        this.bookRestClient = bookRestClient;
    }

    @Override
    public List<PurchaseOrderDto> findAll() {
        return purchaseOrderRepository.streamAll()
                .map(this::toDto)
                .toList();
    }

    @Override
    public Optional<PurchaseOrderDto> findById(Long id) {
        return purchaseOrderRepository.findByIdOptional(id)
                .map(this::toDto);
    }

    @Override
    public List<PurchaseOrderDto> findByCustomerId(Long customerId) {
        return purchaseOrderRepository.findByCustomerId(customerId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public PurchaseOrderDto create(PurchaseOrderDto orderDto) {
        Customer customer = customerRepository.findByIdOptional(orderDto.getCustomerId())
                .orElseThrow(() -> new NotFoundException("Customer not found: " + orderDto.getCustomerId()));

        PurchaseOrder order = new PurchaseOrder();
        order.setCustomer(customer);
        order.setPlacedOn(orderDto.getPlacedOn() != null ? orderDto.getPlacedOn() : LocalDateTime.now());
        order.setDeliveredOn(orderDto.getDeliveredOn());
        order.setStatus(orderDto.getStatus() != null ? orderDto.getStatus() : 0);
        order.setTotal(orderDto.getTotal() != null ? orderDto.getTotal() : 0);

        purchaseOrderRepository.persist(order);
        purchaseOrderRepository.flush();

        List<LineItem> createdItems = new ArrayList<>();
        if (orderDto.getLineItems() != null) {
            int nextIdx = 1;
            for (LineItemDto itemDto : orderDto.getLineItems()) {
                int idx = itemDto.getIdx() != null ? itemDto.getIdx() : nextIdx;
                nextIdx = Math.max(nextIdx + 1, idx + 1);

                LineItem item = new LineItem();
                item.setId(new LineItemId(order.getId(), idx));
                item.setBookIsbn(itemDto.getBookIsbn());
                item.setQuantity(itemDto.getQuantity() != null ? itemDto.getQuantity() : 1);
                item.setPurchaseOrder(order);

                lineItemRepository.persist(item);
                createdItems.add(item);
            }
        }
        order.setLineItems(createdItems);

        return toDto(order);
    }

    @Override
    public Optional<PurchaseOrderDto> update(Long id, PurchaseOrderDto orderDto) {
        return purchaseOrderRepository.findByIdOptional(id).map(existing -> {
            if (orderDto.getPlacedOn() != null) {
                existing.setPlacedOn(orderDto.getPlacedOn());
            }
            if (orderDto.getDeliveredOn() != null) {
                existing.setDeliveredOn(orderDto.getDeliveredOn());
            }
            if (orderDto.getStatus() != null) {
                existing.setStatus(orderDto.getStatus());
            }
            if (orderDto.getTotal() != null) {
                existing.setTotal(orderDto.getTotal());
            }
            return toDto(existing);
        });
    }

    @Override
    public boolean delete(Long id) {
        return purchaseOrderRepository.deleteById(id);
    }

    public PurchaseOrderDto toDto(PurchaseOrder order) {
        List<LineItem> items = lineItemRepository.findByOrderId(order.getId());
        List<LineItemDto> itemDtos = items.stream()
                .map(this::toLineItemDto)
                .toList();

        return PurchaseOrderDto.builder()
                .id(order.getId())
                .customerId(order.getCustomer() != null ? order.getCustomer().getId() : null)
                .placedOn(order.getPlacedOn())
                .deliveredOn(order.getDeliveredOn())
                .status(order.getStatus())
                .total(order.getTotal())
                .lineItems(itemDtos)
                .build();
    }

    private LineItemDto toLineItemDto(LineItem item) {
        BookDto book = null;
        try {
            book = bookRestClient.findByIsbn(item.getBookIsbn());
        } catch (Exception e) {
            System.err.println("Error consultando libro " + item.getBookIsbn() + " en app-books: " + e.getMessage());
        }

        return LineItemDto.builder()
                .idx(item.getId() != null ? item.getId().getIdx() : null)
                .bookIsbn(item.getBookIsbn())
                .quantity(item.getQuantity())
                .book(book)
                .build();
    }
}

package com.tranthai.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tranthai.dto.OrderDtos.*;
import com.tranthai.model.Order;
import com.tranthai.model.Product;
import com.tranthai.repository.OrderRepository;
import com.tranthai.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository repo;
    private final ObjectMapper objectMapper;
    private final ProductRepository productRepository;

    public List<OrderResponse> getAll() {
        return repo.findAllByOrderByOrderDateDesc()
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public OrderResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    public List<OrderResponse> getByCustomer(Long customerId) {
        return repo.findByCustomerId(customerId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public OrderResponse create(CreateOrderRequest req) {
        // Trừ tồn kho cho từng sản phẩm trong đơn hàng
        if (req.getItems() != null) {
            for (OrderItemRequest item : req.getItems()) {
                if (item.getId() != null && item.getQty() != null && item.getQty() > 0) {
                    productRepository.findById(item.getId()).ifPresent(product -> {
                        int newStock = product.getStock() - item.getQty();
                        if (newStock < 0) newStock = 0;
                        product.setStock(newStock);
                        productRepository.save(product);
                    });
                }
            }
        }

        Order o = new Order();
        o.setCustomerId(req.getCustomerId());
        o.setCustomerName(req.getCustomerName());
        o.setPhone(req.getPhone());
        o.setAddress(req.getAddress());
        o.setTotal(req.getTotal());
        o.setPayment(req.getPayment());
        o.setNote(req.getNote());
        try {
            o.setItems(objectMapper.writeValueAsString(req.getItems()));
        } catch (Exception e) {
            o.setItems("[]");
        }
        return toResponse(repo.save(o));
    }

    public OrderResponse updateStatus(Long id, UpdateStatusRequest req) {
        Order o = findOrThrow(id);
        o.setStatus(req.getStatus());
        return toResponse(repo.save(o));
    }

    // ── helpers ──────────────────────────────────────────────
    private Order findOrThrow(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng id=" + id));
    }

    private OrderResponse toResponse(Order o) {
        OrderResponse r = new OrderResponse();
        r.setId(o.getId());
        r.setCustomerId(o.getCustomerId());
        r.setCustomerName(o.getCustomerName());
        r.setPhone(o.getPhone());
        r.setAddress(o.getAddress());
        r.setItems(o.getItems());
        r.setTotal(o.getTotal());
        r.setPayment(o.getPayment());
        r.setOrderDate(o.getOrderDate());
        r.setStatus(o.getStatus());
        r.setNote(o.getNote());
        return r;
    }
}
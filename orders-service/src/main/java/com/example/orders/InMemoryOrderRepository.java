package com.example.orders;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

@Repository
public class InMemoryOrderRepository {
    private final AtomicLong nextId = new AtomicLong(1);
    private final Map<Long, OrderRecord> orders = new ConcurrentHashMap<>();

    public OrderRecord save(String customer, String item, double price) {
        long id = nextId.getAndIncrement();
        OrderRecord order = new OrderRecord(id, customer, item, price);
        orders.put(id, order);
        return order;
    }

    public int count() {
        return orders.size();
    }
}

package com.booknest.booknest_backend.service;

import com.booknest.booknest_backend.dto.CheckoutRequest;
import com.booknest.booknest_backend.dto.OrderItemResponse;
import com.booknest.booknest_backend.dto.OrderResponse;

import com.booknest.booknest_backend.entity.*;

import com.booknest.booknest_backend.exception.EmptyCartException;
import com.booknest.booknest_backend.exception.InsufficientStockException;
import com.booknest.booknest_backend.exception.ResourceNotFoundException;

import com.booknest.booknest_backend.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrdersRepository ordersRepository;
    private final OrderItemsRepository orderItemsRepository;
    private final CartRepository cartRepository;
    private final CartItemsRepository cartItemsRepository;
    private final BooksRepository booksRepository;

    public OrderService(
            OrdersRepository ordersRepository,
            OrderItemsRepository orderItemsRepository,
            CartRepository cartRepository,
            CartItemsRepository cartItemsRepository,
            BooksRepository booksRepository) {

        this.ordersRepository = ordersRepository;
        this.orderItemsRepository = orderItemsRepository;
        this.cartRepository = cartRepository;
        this.cartItemsRepository = cartItemsRepository;
        this.booksRepository = booksRepository;
    }

    @Transactional
    public OrderResponse checkout(
            Long userId,
            CheckoutRequest request) {

        Cart cart =
                cartRepository.findByUserId(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Cart not found"
                                ));

        List<CartItems> cartItems =
                cartItemsRepository.findByCartId(
                        cart.getId()
                );

        if (cartItems.isEmpty()) {
            throw new EmptyCartException(
                    "Cannot checkout with an empty cart"
            );
        }

        BigDecimal total =
                BigDecimal.ZERO;

        List<Books> lockedBooks =
                new ArrayList<>();

        for (CartItems cartItem : cartItems) {

            Books book =
                    booksRepository.findWithLockById(
                            cartItem.getBookId()
                    ).orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Book not found"
                            ));

            if (cartItem.getQuantity() > book.getStock()) {

                throw new InsufficientStockException(
                        "Insufficient stock for book: "
                                + book.getTitle()
                );
            }

            BigDecimal subtotal =
                    book.getPrice()
                            .multiply(
                                    BigDecimal.valueOf(
                                            cartItem.getQuantity()
                                    )
                            );

            total = total.add(subtotal);

            lockedBooks.add(book);
        }

        Orders order = new Orders();

        order.setUserId(userId);
        order.setTotalAmount(total);
        order.setStatus("PLACED");

        order.setCustomerName(
                request.customerName()
        );

        order.setEmail(
                request.email()
        );

        order.setPhone(
                request.phone()
        );

        order.setAddress(
                request.address()
        );

        order.setCity(
                request.city()
        );

        order.setState(
                request.state()
        );

        order.setPincode(
                request.pincode()
        );

        Orders savedOrder =
                ordersRepository.save(order);

        List<OrderItemResponse> itemResponses =
                new ArrayList<>();

        for (int i = 0;
             i < cartItems.size();
             i++) {

            CartItems cartItem =
                    cartItems.get(i);

            Books book =
                    lockedBooks.get(i);

            OrderItems orderItem =
                    new OrderItems();

            orderItem.setOrderId(
                    savedOrder.getId()
            );

            orderItem.setBookId(
                    book.getId()
            );

            orderItem.setQuantity(
                    cartItem.getQuantity()
            );

            /*
             * Save the price at checkout time.
             */
            orderItem.setPrice(
                    book.getPrice()
            );

            orderItemsRepository.save(orderItem);

            BigDecimal subtotal =
                    book.getPrice()
                            .multiply(
                                    BigDecimal.valueOf(
                                            cartItem.getQuantity()
                                    )
                            );

            itemResponses.add(
                    new OrderItemResponse(
                            book.getId(),
                            book.getTitle(),
                            book.getPrice(),
                            cartItem.getQuantity(),
                            subtotal
                    )
            );

            /*
             * Reduce inventory.
             */
            book.setStock(
                    book.getStock()
                            - cartItem.getQuantity()
            );

            booksRepository.save(book);
        }

        /*
         * Checkout succeeded.
         * Remove everything from the cart.
         */
        cartItemsRepository.deleteByCartId(
                cart.getId()
        );

        return new OrderResponse(
                savedOrder.getId(),
                savedOrder.getUserId(),
                savedOrder.getTotalAmount(),
                savedOrder.getStatus(),
                savedOrder.getOrderDate(),
                savedOrder.getCustomerName(),
                savedOrder.getEmail(),
                savedOrder.getPhone(),
                savedOrder.getAddress(),
                savedOrder.getCity(),
                savedOrder.getState(),
                savedOrder.getPincode(),
                itemResponses
        );
    }

    public List<OrderResponse> getMyOrders(
            Long userId) {

        return ordersRepository
                .findByUserIdOrderByOrderDateDesc(userId)
                .stream()
                .map(this::buildOrderResponse)
                .toList();
    }

    public OrderResponse getMyOrder(
            Long userId,
            Long orderId) {

        Orders order =
                ordersRepository
                        .findByIdAndUserId(
                                orderId,
                                userId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Order not found"
                                ));

        return buildOrderResponse(order);
    }

    public List<OrderResponse> getAllOrders() {

        return ordersRepository.findAll()
                .stream()
                .map(this::buildOrderResponse)
                .toList();
    }

    @Transactional
    public OrderResponse updateStatus(
            Long orderId,
            String newStatus) {

        Orders order =
                ordersRepository.findById(orderId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Order not found"
                                ));

        String currentStatus =
                order.getStatus();

        validateStatusTransition(
                currentStatus,
                newStatus
        );

        order.setStatus(newStatus);

        Orders savedOrder =
                ordersRepository.save(order);

        return buildOrderResponse(savedOrder);
    }

    private void validateStatusTransition(
            String current,
            String next) {

        if ("PLACED".equals(current)
                && ("SHIPPED".equals(next)
                || "CANCELLED".equals(next))) {
            return;
        }

        if ("SHIPPED".equals(current)
                && "DELIVERED".equals(next)) {
            return;
        }

        throw new IllegalArgumentException(
                "Invalid order status transition: "
                        + current
                        + " -> "
                        + next
        );
    }

    private OrderResponse buildOrderResponse(
            Orders order) {

        List<OrderItems> items =
                orderItemsRepository.findByOrderId(
                        order.getId()
                );

        List<OrderItemResponse> itemResponses =
                new ArrayList<>();

        for (OrderItems item : items) {

            Books book =
                    booksRepository.findById(
                            item.getBookId()
                    ).orElse(null);

            String title =
                    book != null
                            ? book.getTitle()
                            : "Book unavailable";

            BigDecimal subtotal =
                    item.getPrice()
                            .multiply(
                                    BigDecimal.valueOf(
                                            item.getQuantity()
                                    )
                            );

            itemResponses.add(
                    new OrderItemResponse(
                            item.getBookId(),
                            title,
                            item.getPrice(),
                            item.getQuantity(),
                            subtotal
                    )
            );
        }

        return new OrderResponse(
                order.getId(),
                order.getUserId(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getOrderDate(),
                order.getCustomerName(),
                order.getEmail(),
                order.getPhone(),
                order.getAddress(),
                order.getCity(),
                order.getState(),
                order.getPincode(),
                itemResponses
        );
    }
}
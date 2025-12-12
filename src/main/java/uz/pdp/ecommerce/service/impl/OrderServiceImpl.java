package uz.pdp.ecommerce.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.ecommerce.common.enums.OrderStatus;
import uz.pdp.ecommerce.common.enums.PaymentStatus;
import uz.pdp.ecommerce.dto.address.AddressCreateDto;
import uz.pdp.ecommerce.dto.order.OrderResponseDto;
import uz.pdp.ecommerce.entity.*;
import uz.pdp.ecommerce.exceptions.ResourceNotFoundException;
import uz.pdp.ecommerce.mapper.OrderMapper;
import uz.pdp.ecommerce.repository.AddressRepository;
import uz.pdp.ecommerce.repository.OrderItemRepository;
import uz.pdp.ecommerce.repository.OrderRepository;
import uz.pdp.ecommerce.service.CartService;
import uz.pdp.ecommerce.service.OrderNumberGeneratorService;
import uz.pdp.ecommerce.service.OrderService;
import uz.pdp.ecommerce.service.ProductService;

import java.time.LocalDateTime;


@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final OrderMapper orderMapper;
    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final ProductService productService;
    private final OrderNumberGeneratorService orderNumberGenerator;
    private final OrderItemRepository orderItemRepository;
    private final AddressRepository addressRepository;


    @Override
    @Transactional
    public OrderResponseDto createOrder(Long userId, AddressCreateDto dto) {
        Cart cart = cartService.getCart(userId);
        if (cart.getItems().isEmpty()) {
            throw new IllegalStateException("Cannot create an order from an empty cart.");
        }

        Order order = orderMapper.fromCreateDto(cart);


        order.setOrderNumber(orderNumberGenerator.generate());
        Address address = toAddress(dto);
        address.setUser(cart.getUser());

        addressRepository.save(address);
        order.setDeliveryAddress(address);


        order.getItems().forEach(item -> {
            boolean stockReduced = productService.reduceStock(item.getProduct().getId(), item.getAmount());
            if (!stockReduced) {
                throw new IllegalStateException("Failed to reduce stock for product: " + item.getProduct().getName());
            }
        });

        Order processedOrder = orderRepository.save(order);
        orderItemRepository.saveAll(processedOrder.getItems());

        cartService.clearCart(userId);
        return orderMapper.toResponseDto(processedOrder);
    }


    @Override
    public OrderResponseDto getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));
        return orderMapper.toResponseDto(order);
    }

    @Override
    public Page<OrderResponseDto> getOrderHistoryForUser(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Order> orderPage = orderRepository.findByUserId(userId, pageable);
        return orderPage.map(orderMapper::toResponseDto);
    }

    @Override
    public OrderResponseDto cancelOrder(Long orderId, String cancellationReason) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
        order.setStatus(OrderStatus.CANCELLED);
        order.setCancellationReason(cancellationReason);
        order.setCancelledAt(LocalDateTime.now());
        orderRepository.save(order);
        return orderMapper.toResponseDto(order);
    }

    @Override
    public Page<OrderResponseDto> getAllOrders(OrderStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Order> orderPage;

        if (status != null) {
            orderPage = orderRepository.findByStatus(status, pageable);
        } else {
            orderPage = orderRepository.findAll(pageable);
        }

        return orderPage.map(orderMapper::toResponseDto);
    }

    @Override
    public OrderResponseDto updateOrderStatus(Long orderId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));
        order.setStatus(newStatus);
        orderRepository.save(order);
        return orderMapper.toResponseDto(order);
    }

    private Address toAddress(AddressCreateDto dto) {
        Address address = new Address();
        address.setRegion(dto.getRegion());
        address.setDistrict(dto.getDistrict());
        address.setStreet(dto.getStreet());
        address.setHouseNumber(dto.getHouseNumber());
        address.setPostalCode(dto.getPostalCode());
        return address;
    }


}

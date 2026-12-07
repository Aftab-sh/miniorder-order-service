
package com.miniorder.order.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.miniorder.order.client.ProductClient;
import com.miniorder.order.client.UserClient;
import com.miniorder.order.dto.ProductResponse;
import com.miniorder.order.dto.UserResponse;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.miniorder.order.dto.OrderItemRequest;
import com.miniorder.order.dto.OrderItemResponse;
import com.miniorder.order.dto.OrderResponse;
import com.miniorder.order.dto.PlaceOrderRequest;
import com.miniorder.order.entity.Order;
import com.miniorder.order.entity.OrderItem;
import com.miniorder.order.entity.OrderStatus;
import com.miniorder.order.repository.OrderRepository;

import com.miniorder.order.exception.ResourceNotFoundException;
import com.miniorder.order.exception.InvalidOrderException;

@Service
public class OrderService
{

	private final OrderRepository orderRepository;
	private final ProductClient productClient;
	private final UserClient userClient;

	public OrderService(
	        OrderRepository orderRepository,
	        ProductClient productClient,
	        UserClient userClient) {

	    this.orderRepository = orderRepository;
	    this.productClient = productClient;
	    this.userClient = userClient;
	}

    // Place a new order
	@Transactional
	public OrderResponse placeOrder(
	        PlaceOrderRequest request,
	        String authorization)
 {

		
		UserResponse user = userClient.getUserById(
		        request.getUserId(), authorization
		);
		
	    Order order = new Order();

	    order.setUserId(request.getUserId());
	    order.setStatus(OrderStatus.PENDING);
	    order.setCreatedAt(LocalDateTime.now());

	    BigDecimal totalAmount = BigDecimal.ZERO;

	    for (OrderItemRequest itemRequest : request.getItems()) {

	        // Fetch product details from Product Service
	        ProductResponse product = productClient.getProductById(
	                itemRequest.getProductId()
	        );

	        // Check product stock
	        if (product.getStockQuantity() < itemRequest.getQuantity()) {
	            throw new InvalidOrderException(
	                    "Insufficient stock for product: " + product.getName()
	            );
	        }
	            
	            productClient.decreaseStock(
	                    product.getId(),
	                    itemRequest.getQuantity()
	            );
	        

	        OrderItem item = new OrderItem();

	        item.setProductId(product.getId());
	        item.setProductName(product.getName());
	        item.setPrice(product.getPrice());
	        item.setQuantity(itemRequest.getQuantity());

	        // Calculate item total using actual product price
	        BigDecimal itemTotal = product.getPrice()
	                .multiply(BigDecimal.valueOf(itemRequest.getQuantity()));

	        totalAmount = totalAmount.add(itemTotal);

	        order.addItem(item);
	    }

	    order.setTotalAmount(totalAmount);

	    Order savedOrder = orderRepository.save(order);

	    return convertToResponse(savedOrder);
	}
    // Get all orders
    public List<OrderResponse> getAllOrders() {

        return orderRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Get order by ID
    public OrderResponse getOrderById(Long id) 
    {
    	
    	Order order = orderRepository.findById(id)
    	        .orElseThrow(() ->
    	            new ResourceNotFoundException("Order not found with ID: " + id)
    	        );



        return convertToResponse(order);
    }

    // Get orders by user ID
    public List<OrderResponse> getOrdersByUserId(Long userId) {

        return orderRepository.findByUserId(userId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Cancel order
    @Transactional
    public OrderResponse cancelOrder(Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Order not found with ID: " + id
                        )
                );

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new InvalidOrderException(
                    "Order is already cancelled"
            );
        }

        // Restore stock for all order items
        for (OrderItem item : order.getItems()) {

            productClient.increaseStock(
                    item.getProductId(),
                    item.getQuantity()
            );
        }

        // Update order status
        order.setStatus(OrderStatus.CANCELLED);

        Order updatedOrder = orderRepository.save(order);

        return convertToResponse(updatedOrder);
    }

    // Convert Entity into Response DTO
    private OrderResponse convertToResponse(Order order) {

        List<OrderItemResponse> itemResponses = order.getItems()
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getProductId(),
                        item.getProductName(),
                        item.getPrice(),
                        item.getQuantity()
                ))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getUserId(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt(),
                itemResponses
        );
    }
    
    
    public ProductResponse testProductCall(Long productId)
    {

        return productClient.getProductById(productId);
    }
    
    
    
    
    
}

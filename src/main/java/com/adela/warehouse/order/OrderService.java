package com.adela.warehouse.order;

import com.adela.warehouse.inventoty_item.InventoryItem;
import com.adela.warehouse.inventoty_item.InventoryItemRepository;
import com.adela.warehouse.mapper.OrderMapper;
import com.adela.warehouse.order.dto.OrderItemWithIdRequest;
import com.adela.warehouse.order.dto.OrderRequest;
import com.adela.warehouse.order.dto.OrderResponse;
import com.adela.warehouse.order.dto.OrderWithItemsResponse;
import com.adela.warehouse.order_item.OrderItem;
import com.adela.warehouse.order_item.OrderItemRepository;
import com.adela.warehouse.order_item.dto.OrderItemRequest;
import com.adela.warehouse.user.User;
import com.adela.warehouse.user.UserRepository;
import com.adela.warehouse.user.UserService;
import jakarta.transaction.Transactional;
import org.apache.logging.log4j.LogManager;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

import org.apache.logging.log4j.Logger;

import static com.adela.warehouse.order.OrderStatus.*;

@Service
public class OrderService {

    private static final Logger LOGGER = LogManager.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final InventoryItemRepository inventoryItemRepository;
    private final UserService userService;
    private final OrderMapper orderMapper;

    public OrderService(OrderRepository orderRepository, OrderItemRepository orderItemRepository, InventoryItemRepository inventoryItemRepository, UserService userService, OrderMapper orderMapper) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.inventoryItemRepository = inventoryItemRepository;
        this.userService = userService;
        this.orderMapper = orderMapper;
    }

    /***** creates a new order, also a list of order items related to that order ****/
    @Transactional
    public OrderWithItemsResponse createOrderWithItems(OrderRequest orderRequest) {

        Order order = new Order();
        List<OrderItem> orderItems = new ArrayList<>();
        order.setUser(getLoggedInUser());

        for (OrderItemRequest request : orderRequest.getOrderItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            InventoryItem inventoryItem = inventoryItemRepository.
                    findById(request.getInventoryItemId()).
                    orElseThrow(() -> new IllegalStateException("Item with id: " + request.getInventoryItemId() + " not found"));

            orderItem.setInventoryItem(inventoryItem);
            orderItem.setRequestedQuantity(request.getRequestedQuantity());
            orderItemRepository.save(orderItem);
            orderItems.add(orderItem);
            LOGGER.info("Order item processed: {}", orderItem);
        }
        order.setItems(orderItems);

        order.setStatus(CREATED);
        orderRepository.save(order);
        OrderWithItemsResponse orderWithItemsResponse = orderMapper.orderToOrderWithItemsResponse(order);
        LOGGER.info("Order created successfully with number: {}", order.getOrderNumber());
        return orderWithItemsResponse;
    }

    /*** add new order items to an existing order ***/
    public OrderWithItemsResponse addItemsFromASpecificOrder(UUID orderNumber, OrderRequest orderRequest) {
        LOGGER.info("Updating items for order with number: {}", orderNumber);

        Order orderToUpdate = orderRepository.findById(orderNumber)
                .orElseThrow(()->
                        new IllegalStateException("Order not found for requested order number"));
        OrderStatus orderToUpdateStatus = orderToUpdate.getStatus();

        if (!getLoggedInUser().getOrders().contains(orderToUpdate)){
            throw new IllegalStateException("Order with number: "+ orderToUpdate + " is not found for this user.");
        }

        if (orderToUpdateStatus != CREATED && orderToUpdateStatus != DECLINED) {
            throw new IllegalStateException("You cannot update your order, since it is " + orderToUpdateStatus + " status");
        }

        List<OrderItem> orderItems = orderToUpdate.getItems();

        orderRequest.getOrderItems().forEach(
                orderItemRequest -> {
                    Long inventoryItemId = orderItemRequest.getInventoryItemId();
                    InventoryItem inventoryItem = inventoryItemRepository.findById(inventoryItemId)
                            .orElseThrow(()-> new IllegalStateException("Inventory Item with id: " + inventoryItemId + " doesn't exist"));
                    List<OrderItem> orderItemsRequested = inventoryItem.getItems();

                    if (!Collections.disjoint(orderItems, orderItemsRequested)) {
                        throw new IllegalStateException("These order items already exist");
                    }
                    OrderItem newOrderItem = new OrderItem();
                    newOrderItem.setInventoryItem(inventoryItem);
                    newOrderItem.setOrder(orderToUpdate);
                    newOrderItem.setRequestedQuantity(orderItemRequest.getRequestedQuantity());
                    orderToUpdate.getItems().add(newOrderItem);
                    orderItemRepository.save(newOrderItem);
                }
        );

        LOGGER.info("Items updated successfully for order with number: {}", orderToUpdate);
        OrderWithItemsResponse orderWithItemsResponse = orderMapper.orderToOrderWithItemsResponse(orderToUpdate);
        return orderWithItemsResponse;
    }

    /******** modifies requested number or order items for a specific order  ************/
    public OrderWithItemsResponse modifyRequestedNumberForOrderItems(UUID orderNumber, List<OrderItemWithIdRequest> orderItemsRequest) {

        Order orderToUpdate = orderRepository.findById(orderNumber)
                .orElseThrow(() ->
                        new IllegalStateException("Order not found for requested order number"));
        OrderStatus orderToUpdateStatus = orderToUpdate.getStatus();

        if (!getLoggedInUser().getOrders().contains(orderToUpdate)) {
            throw new IllegalStateException("Order with number: " + orderToUpdate + " is not found for this user.");
        }

        if (orderToUpdateStatus != CREATED && orderToUpdateStatus != DECLINED) {
            throw new IllegalStateException("You cannot update your order, since it is " + orderToUpdateStatus + " status");
        }
        List<OrderItem> orderItems = orderToUpdate.getItems();

        orderItemsRequest.forEach(
                orderItemWithIdRequest -> {
                    Long orderItemId = orderItemWithIdRequest.getOrderItemId();
                    OrderItem orderItemToModify = orderItemRepository
                            .findById(orderItemId).orElseThrow(() -> new IllegalStateException("Order item don't exist"));
                    if (orderItems.contains(orderItemToModify)) {
                        orderItemToModify.setRequestedQuantity(orderItemWithIdRequest.getRequestedQuantity());
                        orderItemRepository.save(orderItemToModify);
                    } else {
                        throw new IllegalStateException("Order Item not found for this order");
                    }
                }
        );

        LOGGER.info("Items updated successfully for order with number: {}", orderToUpdate);
        OrderWithItemsResponse orderWithItemsResponse = orderMapper.orderToOrderWithItemsResponse(orderToUpdate);
        return orderWithItemsResponse;
    }

    /******** delete order items of an order ,by their Ids **********/
    public OrderWithItemsResponse deleteOrderItemsForSpecificOrder(UUID orderNumber, List<Long> orderItemIds){
        LOGGER.info("Deleting order items for order with number: {}", orderNumber);

        Order orderToUpdate = orderRepository.findById(orderNumber)
                .orElseThrow(()-> new IllegalStateException("Order not found for requested order number: " + orderNumber));

        if (!getLoggedInUser().getOrders().contains(orderToUpdate)){
            throw new IllegalStateException("Order with number: "+ orderToUpdate + " is not found for this user.");
        }

        OrderStatus orderToDeleteStatus = orderToUpdate.getStatus();
        if (orderToDeleteStatus != CREATED && orderToDeleteStatus != DECLINED) {
            throw new IllegalStateException("You cannot update your order, since it is " + orderToDeleteStatus + " status");
        }

        List<OrderItem> orderItemsFromOrder = orderToUpdate.getItems();
        List<OrderItem> orderItemsToDelete = orderItemRepository.findAllById(orderItemIds);

        if (!new HashSet<>(orderItemsFromOrder).containsAll(orderItemsToDelete)) {
            LOGGER.warn("Order items don't exist for order number: {}", orderNumber);
            throw new IllegalStateException("These order items requested don't exist for this order number");
        }
        orderItemsToDelete.forEach(orderItem -> orderItemRepository.deleteById(orderItem.getId()));

        orderToUpdate.getItems().removeAll(orderItemsToDelete);
        OrderWithItemsResponse orderWithItemsResponse = orderMapper.orderToOrderWithItemsResponse(orderToUpdate);
        LOGGER.info("Order items deleted successfully for order with number: {}", orderNumber);
        return orderWithItemsResponse;
    }

    /******* cancels an order based on requested conditions **********/
    public OrderWithItemsResponse cancelOrder(UUID orderNumber){

        Order orderToCancel = orderRepository.findById(orderNumber)
                .orElseThrow(() -> new IllegalStateException("Order not found for requested order number: " + orderNumber));

        OrderStatus orderToCancelStatus = orderToCancel.getStatus();

        if (!getLoggedInUser().getOrders().contains(orderToCancel)){
            throw new IllegalStateException("Order with number: " + orderToCancel + " is not found for this user.");
        }

        if(orderToCancelStatus == FULFILLED || orderToCancelStatus == UNDER_DELIVERY){
            throw new IllegalStateException("You cannot cancel order with number " + orderNumber
                    + "in current status: " + orderToCancel.getStatus());
        }
        else if (orderToCancelStatus == CANCELED){
            throw new IllegalStateException("Order with number: " + orderNumber + " is already canceled");
        }

        orderToCancel.setStatus(CANCELED);
        orderRepository.save(orderToCancel);
        OrderWithItemsResponse orderWithItemsResponse = orderMapper.orderToOrderWithItemsResponse(orderToCancel);
        return orderWithItemsResponse;
    }

    /******** submits an order which is already created or declined *********/
    public OrderWithItemsResponse submitOrder(UUID orderNumber){

        Order orderToSubmit = orderRepository.findById(orderNumber)
                .orElseThrow(() -> new IllegalStateException("Order not found for requested order number"));
        OrderStatus orderToSubmitStatus = orderToSubmit.getStatus();

        if (!getLoggedInUser().getOrders().contains(orderToSubmit)){
            throw new IllegalStateException("Order with number: " + orderNumber + " is not found for this user.");
        }

        if (orderToSubmitStatus != CREATED && orderToSubmitStatus != DECLINED) {
            throw new IllegalStateException("You cannot submit your order, since it is " + orderToSubmit.getStatus() + " status");
        }

        orderToSubmit.setStatus(AWAITING_APPROVAL);
        orderToSubmit.setSubmittedDate(LocalDate.now());
        orderRepository.save(orderToSubmit);
        LOGGER.info("Order with number {} has been successfully canceled.", orderNumber);
        OrderWithItemsResponse orderWithItemsResponse = orderMapper.orderToOrderWithItemsResponse(orderToSubmit);
        return orderWithItemsResponse;
    }

    /********* gets all orders made from the user and filters those by status **********/
    public List<OrderWithItemsResponse> fetchOrdersByStatus(OrderStatus status){

        List<OrderWithItemsResponse> ordersByStatus = getLoggedInUser().getOrders().stream()
                .filter(order -> order.getStatus() == status)
                .map(orderMapper::orderToOrderWithItemsResponse)
                .toList();

        LOGGER.info("Orders fetched successfully for status {}: {}", status, ordersByStatus.size());

        return ordersByStatus;
    }

    /***** admin can update deadLine Date for an order ******/
    public void updateDeadlineDate(UUID orderNumber, LocalDate deadlineDate){

        Order orderToUpdate = orderRepository.findById(orderNumber)
                .orElseThrow(() -> new IllegalStateException("Order not found for requested order number: " + orderNumber));

        long period = ChronoUnit.DAYS.between(orderToUpdate.getSubmittedDate(), deadlineDate);

        LOGGER.info("Calculated period between two dates: {}", period);

        if (period > 30){
            throw new IllegalStateException("Maximum period between submitted date and deadline date cannot be greater then 30");
        }
        else if (period < 0){
            throw new IllegalStateException("This date has passed. Change deadline date to the upcoming dates");
        }

        orderToUpdate.setDeadlineDate(deadlineDate);
        orderRepository.save(orderToUpdate);
        LOGGER.info("Deadline date updated successfully for order with number: {}", orderNumber);
    }

    /****** find all orders by status in the warehouse, also sort them by newest submitted Date  ****/
    public List<OrderResponse> findAllWarehouseOrdersByStatus(OrderStatus status){
        List<Order> warehouseOrders = orderRepository.findAllByStatus(status);
        List<OrderResponse> orderResponses = warehouseOrders.stream()
                .map(orderMapper::orderToOrderResponse)
                .sorted(Comparator.comparing(OrderResponse::getSubmittedDate,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());

        return orderResponses;
    }

    /***** finds detailed information for an order in warehouse *****/
    public OrderWithItemsResponse findOrderInWarehouse(UUID orderNumber){
        Order order = orderRepository.findById(orderNumber)
                .orElseThrow(() -> new IllegalStateException("Order not found for requested order number: " + orderNumber));
        OrderWithItemsResponse detailedOrder = orderMapper.orderToOrderWithItemsResponse(order);
        return detailedOrder;
    }

    /***** changes status to orders that are waiting to be approved or declined  *****/
    public OrderResponse approveOrDeclineAnOrder(UUID orderNumber, OrderRequest request){
        Order order = orderRepository.findById(orderNumber)
                .orElseThrow(() -> new IllegalStateException("Order not found for requested order number: " + orderNumber));

        OrderStatus requestedStatus = request.getStatus();

        if (order.getStatus() == AWAITING_APPROVAL){
            order.setStatus(requestedStatus);
            if (requestedStatus == DECLINED){
                order.setReason(request.getReason());
            }
            orderRepository.save(order);
            LOGGER.info("Order status changed successfully." +
                    " Order number: {}, New status: {}", orderNumber, requestedStatus);
        }
        else {
            LOGGER.warn("Actual order status is: {}", order.getStatus());
            throw new IllegalStateException("You only can approve or decline  an order which has has status of awaiting for approval!");
        }
        return orderMapper.orderToOrderResponse(order);
    }

    /****** gets User that is logged in the moment ******/
    private User getLoggedInUser() {
       return userService.getLoggedInUser();
    }

}
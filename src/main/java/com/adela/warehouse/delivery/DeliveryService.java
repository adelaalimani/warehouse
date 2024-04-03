package com.adela.warehouse.delivery;

import com.adela.warehouse.delivery.dto.DeliveryRequest;
import com.adela.warehouse.delivery.dto.DeliveryResponse;
import com.adela.warehouse.inventoty_item.InventoryItem;
import com.adela.warehouse.inventoty_item.InventoryItemRepository;
import com.adela.warehouse.mapper.DeliveryMapper;
import com.adela.warehouse.order.Order;
import com.adela.warehouse.order.OrderRepository;
import com.adela.warehouse.order_item.OrderItem;
import com.adela.warehouse.truck.Truck;
import com.adela.warehouse.truck.TruckRepository;
import jakarta.transaction.Transactional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.adela.warehouse.order.OrderStatus.*;

@Service
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final OrderRepository orderRepository;
    private final TruckRepository truckRepository;
    private final InventoryItemRepository inventoryItemRepository;
    private final DeliveryMapper mapper;

    private static final Logger LOGGER = LogManager.getLogger(DeliveryService.class);


    public DeliveryService(DeliveryRepository deliveryRepository, OrderRepository orderRepository, TruckRepository truckRepository, InventoryItemRepository inventoryItemRepository, DeliveryMapper mapper) {
        this.deliveryRepository = deliveryRepository;
        this.orderRepository = orderRepository;
        this.truckRepository = truckRepository;
        this.inventoryItemRepository = inventoryItemRepository;
        this.mapper = mapper;
    }

    /******* schedules a date to deliver all orders specified and trucks chosen to transport them ******/
    @Transactional
    public DeliveryResponse scheduleDeliveryForApprovedOrders(DeliveryRequest request){

        List<Order> getAllOrderByIds = orderRepository.findAllById(request.getOrderIds());
        if (getAllOrderByIds.isEmpty()){
            throw new IllegalStateException("Orders with ids: " + request.getOrderIds() + " not found");
        }
        List<Truck> getAllTrucksByIds = truckRepository.findAllById(request.getTruckIds());
        if (getAllTrucksByIds.isEmpty()){
            throw new IllegalStateException("Trucks with ids: " + request.getTruckIds() + " not found");
        }

        LocalDate scheduledDate = request.getScheduledDate();

        if (isWeekend(scheduledDate)){
            LOGGER.warn("Scheduled Date from request : " + scheduledDate + " is day of weekend");
            throw new IllegalStateException("You cannot schedule a delivery to be made on weekends!.");
        }
        Delivery delivery = new Delivery();
        delivery.setScheduledDate(scheduledDate);

        List<Order> orders = ordersCanByScheduledOnThatDay(getAllOrderByIds, scheduledDate, delivery);

        double totalTrucksContainerVolume = getAllTrucksByIds.stream().mapToDouble(Truck::getContainerVolume).sum();
        LOGGER.info("Total trucks container volume: " + totalTrucksContainerVolume);

        double totalOrdersVolume = totalOrdersVolume(orders);
        LOGGER.info("Total orders volume: " + totalOrdersVolume);
        if (totalTrucksContainerVolume < totalOrdersVolume) {
            throw new IllegalStateException("Total Orders Volume cannot be greater then totals trucks volume!");
        }

        delivery.setOrders(orders);
        delivery.setTrucks(getAllTrucksByIds);

        getAllTrucksByIds.forEach(
                truck -> {
                    truck.setDelivery(delivery);
                    truckRepository.save(truck);
                });
        deliveryRepository.save(delivery);
        return mapper.deliveryToDeliveryResponse(delivery);

    }

    /****  finds all the possible days that an order can be delivered ***/
    public List<LocalDate> findAllDaysASpecificOrderCanBeScheduled(UUID orderNumber){
        Order order = orderRepository.findById(orderNumber).orElseThrow();

        List<LocalDate> datesInRange = getDatesBetween(order.getSubmittedDate(), order.getDeadlineDate());
         return datesInRange.stream()
                .filter(localDate -> !isWeekend(localDate) && !localDate.isBefore(LocalDate.now()))
                .collect(Collectors.toList());
    }

    /**** scheduled cronjob that runs daily at 11:59 PM and updates status of the
     * orders that have been delivered that day ***/
    @Scheduled(cron = "0 59 23 * * *")
    public void updateDeliveryStatus() {
        List<Delivery> scheduledDeliveries = deliveryRepository.findAllByScheduledDate(LocalDate.now());
        scheduledDeliveries.forEach(delivery ->
                delivery.getOrders().forEach(
                        order -> {
                            order.setStatus(FULFILLED);
                            orderRepository.save(order);
                        }
                ));
    }

    /**
     * Checks if orders scheduled for delivery fulfill all defined restrictions.
     */
    private List<Order> ordersCanByScheduledOnThatDay(List<Order> orders, LocalDate scheduledDate, Delivery delivery){
        List<Order> orderList = new ArrayList<>();
        for (Order order : orders) {
            if (order.getStatus() != APPROVED) {
                throw new IllegalStateException("Order with number: " + order.getOrderNumber() + " is not approved for delivering");
            }
            if (!isScheduledDateCorrect(order, scheduledDate)) {
                throw new IllegalStateException("Scheduled date for order with number: " + order.getOrderNumber() +
                        " is not correct, it should be between "
                        + order.getSubmittedDate() + " and " + order.getDeadlineDate());
            }
            for (OrderItem orderItem : order.getItems() ){
                InventoryItem inventoryItem = orderItem.getInventoryItem();

                int quantity = orderItem.getInventoryItem().getQuantity();
                LOGGER.info("Quantity of " + inventoryItem.getName() + " before: " + quantity);
                quantity = quantity - orderItem.getRequestedQuantity();
                inventoryItem.setQuantity(quantity);
                LOGGER.info("Quantity of " + inventoryItem.getName() + " after: " + quantity);

                inventoryItemRepository.save(inventoryItem);
            }
            order.setStatus(UNDER_DELIVERY);
            order.setDelivery(delivery);
            orderRepository.save(order);

            orderList.add(order);
        }
        return orderList;
    }

    /***** Gets volume of all orders  ******/
    private double totalOrdersVolume(List<Order> orders){
        return orders.stream()
                .flatMapToDouble(order -> order.getItems().stream()
                        .mapToDouble(item ->
                                item.getInventoryItem().getPackageVolume() * item.getRequestedQuantity())).sum();
    }

    /***** Checks if scheduled Date is weekend ******/
    private boolean isWeekend(LocalDate scheduledDate){
        DayOfWeek dayOfWeek = scheduledDate.getDayOfWeek();
        return dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY;
    }

    /***** Checks if scheduled Date is valid ******/
    private boolean isScheduledDateCorrect(Order order, LocalDate scheduledDate){
        LocalDate submittedDate = order.getSubmittedDate();
        LocalDate deadLineDate = order.getDeadlineDate();
        return (scheduledDate.isEqual(submittedDate) || scheduledDate.isAfter(submittedDate))
                && (scheduledDate.isEqual(deadLineDate) || scheduledDate.isBefore(deadLineDate))
                && !scheduledDate.isBefore(LocalDate.now());
    }

    /*********  Gets all the dates between submitted Date and deadline Date **********/
    private List<LocalDate> getDatesBetween(LocalDate submittedDate, LocalDate deadlineDate) {
        return submittedDate.datesUntil(deadlineDate.plusDays(1)).collect(Collectors.toList());
    }

}

package ca.streeteats.innovators.smartfoodtrucktracker.fragments.models;

import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

import ca.streeteats.innovators.smartfoodtrucktracker.models.Order;
import ca.streeteats.innovators.smartfoodtrucktracker.models.OrderItem;

public class OrderTest {

    private Order order;

    @Before
    public void setUp() {
        List<OrderItem> items = Arrays.asList(
                new OrderItem("Burger", 2, 5.0),
                new OrderItem("Fries", 1, 2.5)
        );

        order = new Order(
                "ORD123",
                "Taco Truck",
                "2025-07-29",
                Order.OrderStatus.READY,
                items,
                12.5
        );
    }

    @Test
    public void testOrderNumber() {
        assertEquals("ORD123", order.getOrderNumber());
        assertNotEquals("WRONG", order.getOrderNumber());
    }

    @Test
    public void testTruckName() {
        assertEquals("Taco Truck", order.getTruckName());
    }

    @Test
    public void testOrderDate() {
        assertEquals("2025-07-29", order.getOrderDate());
    }

    @Test
    public void testStatus() {
        assertEquals(Order.OrderStatus.READY, order.getStatus());
    }

    @Test
    public void testItemsNotNull() {
        assertNotNull(order.getItems());
        assertEquals(2, order.getItems().size());
    }

    @Test
    public void testTotalPrice() {
        assertEquals(12.5, order.getTotalPrice(), 0.0);
    }

    @Test
    public void testStatusColorHex() {
        assertEquals("#4CAF50", order.getStatus().getColorHex());
    }

    @Test
    public void testStatusDisplayName() {
        assertEquals("Ready", order.getStatus().getDisplayName());
    }

    @Test
    public void testInvalidStatusFalse() {
        assertFalse(order.getStatus() == Order.OrderStatus.CANCELLED);
    }

    @Test
    public void testItemsContainsBurger() {
        boolean containsBurger = order.getItems().stream()
                .anyMatch(item -> item.getItemName().equals("Burger"));
        assertTrue(containsBurger);
    }
}

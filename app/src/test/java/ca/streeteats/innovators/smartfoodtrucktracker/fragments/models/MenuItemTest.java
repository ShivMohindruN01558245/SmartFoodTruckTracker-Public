package ca.streeteats.innovators.smartfoodtrucktracker.fragments.models;

import org.junit.Before;
import org.junit.Test;

import ca.streeteats.innovators.smartfoodtrucktracker.models.MenuItem;

import static org.junit.Assert.*;

public class MenuItemTest {

    private MenuItem item;

    @Before
    public void setUp() {
        item = new MenuItem(
                "Poutine",
                "Classic Canadian fries",
                6.99,
                "Main",
                true
        );
        item.setId("item123");
    }

    @Test
    public void testName() {
        assertEquals("Poutine", item.getName());
    }

    @Test
    public void testDescription() {
        assertEquals("Classic Canadian fries", item.getDescription());
    }

    @Test
    public void testPrice() {
        assertEquals(6.99, item.getPrice(), 0.0);
        assertNotEquals(10.0, item.getPrice(), 0.0);
    }

    @Test
    public void testCategory() {
        assertEquals("Main", item.getCategory());
    }

    @Test
    public void testAvailability() {
        assertTrue(item.isAvailable());
    }

    @Test
    public void testSetUnavailable() {
        item.setAvailable(false);
        assertFalse(item.isAvailable());
    }

    @Test
    public void testSetNewPrice() {
        item.setPrice(8.49);
        assertEquals(8.49, item.getPrice(), 0.0);
    }

    @Test
    public void testSetNewCategory() {
        item.setCategory("Side");
        assertEquals("Side", item.getCategory());
    }

    @Test
    public void testId() {
        assertEquals("item123", item.getId());
        assertNotNull(item.getId());
    }

    @Test
    public void testChangeName() {
        item.setName("Loaded Poutine");
        assertEquals("Loaded Poutine", item.getName());
    }
}

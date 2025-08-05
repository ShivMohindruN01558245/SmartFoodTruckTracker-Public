package ca.streeteats.innovators.smartfoodtrucktracker.fragments.models;

import org.junit.Before;
import org.junit.Test;

import ca.streeteats.innovators.smartfoodtrucktracker.models.FoodTruck;

import static org.junit.Assert.*;

public class FoodTruckTest {

    private FoodTruck truck;

    @Before
    public void setUp() {
        truck = new FoodTruck(
                "Taco Express",
                "Mexican",
                43.65107,
                -79.347015,
                true,
                4.5f,
                2.1f
        );
    }

    @Test
    public void testNameGetterSetter() {
        truck.setName("Burger House");
        assertEquals("Burger House", truck.getName());
    }

    @Test
    public void testFoodTypeGetterSetter() {
        truck.setFoodType("American");
        assertEquals("American", truck.getFoodType());
    }

    @Test
    public void testLatitudeGetterSetter() {
        truck.setLatitude(40.7128);
        assertEquals(40.7128, truck.getLatitude(), 0.0001);
    }

    @Test
    public void testLongitudeGetterSetter() {
        truck.setLongitude(-74.0060);
        assertEquals(-74.0060, truck.getLongitude(), 0.0001);
    }

    @Test
    public void testIsOpenGetterSetter() {
        truck.setOpen(false);
        assertFalse(truck.isOpen());
    }

    @Test
    public void testRatingGetterSetter() {
        truck.setRating(3.9f);
        assertEquals(3.9f, truck.getRating(), 0.0);
    }

    @Test
    public void testDistanceGetterSetter() {
        truck.setDistance(5.2f);
        assertEquals(5.2f, truck.getDistance(), 0.0);
    }

    @Test
    public void testFavoriteGetterSetter() {
        truck.setFavorite(true);
        assertTrue(truck.isFavorite());
    }

    @Test
    public void testImageUrlGetterSetter() {
        truck.setImageUrl("http://example.com/truck.jpg");
        assertEquals("http://example.com/truck.jpg", truck.getImageUrl());
    }

    @Test
    public void testDistanceStringNotNull() {
        assertNotNull(truck.getDistanceString());
        assertEquals("2.1 miles away", truck.getDistanceString());
    }
}

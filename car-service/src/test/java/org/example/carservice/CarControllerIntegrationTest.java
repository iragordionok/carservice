package org.example.carservice;


import org.example.carservice.model.Car;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(locations = "classpath:application-test.properties")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class CarControllerIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    private TestRestTemplate authRestTemplate;
    private Car car;

    @BeforeEach
    void setup() {
        authRestTemplate = restTemplate.withBasicAuth("admin", "admin");
        car = new Car(null, "BMW X5", "Black", 50000.0,1L);
    }

    @Test
    void testCreateCar() {
        ResponseEntity<Car> response = authRestTemplate.postForEntity("/cars", car, Car.class);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody().getId());
        assertEquals("BMW X5", response.getBody().getModel());
        assertEquals("Black", response.getBody().getColor());
        assertEquals(50000.0, response.getBody().getPrice());
    }

    @Test
    void testGetCarNotFound() {
        ResponseEntity<Car> response = authRestTemplate.getForEntity("/cars/999", Car.class);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testUpdateCar() {
        Car created = authRestTemplate.postForObject("/cars", car, Car.class);
        assertNotNull(created);

        Car updateCar = new Car(null, "Honda Accord", "White", 30000.0, 1L);

        ResponseEntity<Car> updateResponse = authRestTemplate.exchange(
                "/cars/" + created.getId(),
                org.springframework.http.HttpMethod.PUT,
                new org.springframework.http.HttpEntity<>(updateCar),
                Car.class
        );

        assertEquals(HttpStatus.OK, updateResponse.getStatusCode());
        assertEquals("Honda Accord", updateResponse.getBody().getModel());
        assertEquals("White", updateResponse.getBody().getColor());
        assertEquals(30000.0, updateResponse.getBody().getPrice());
    }

    @Test
    void testDeleteCar() {
        Car created = authRestTemplate.postForObject("/cars", car, Car.class);
        assertNotNull(created);

        authRestTemplate.delete("/cars/" + created.getId());

        ResponseEntity<Car> response = authRestTemplate.getForEntity("/cars/" + created.getId(), Car.class);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testGetAllCars() {
        authRestTemplate.postForEntity("/cars", car, Car.class);

        Car car2 = new Car(null, "Honda Civic", "Red", 25000.0, 1L);
        authRestTemplate.postForEntity("/cars", car2, Car.class);

        ResponseEntity<Car[]> response = authRestTemplate.getForEntity("/cars", Car[].class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().length >= 2);
    }
}

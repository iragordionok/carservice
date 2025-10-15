package org.example.carservice;

import org.example.carservice.model.Car;
import org.example.carservice.repository.CarRepository;
import org.example.carservice.service.impl.CarServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class CarServiceImplUnitTes {
    @Mock
    private CarRepository carRepository;

    @InjectMocks
    private CarServiceImpl carService;

    @Test
    void testCreateUser() {
        Car car = new Car(1L, "BMW", "black", 5000000.0, 1L);
        when(carRepository.save(any())).thenReturn(car);
        Car result = carService.createCar(car);
        assertEquals("Nick",result.getModel());
    }

    @Test
    void testUpdateCar() {
        Car carexist = new Car(1L, "BMW", "black", 5000000.0, 1L);
        when(carRepository.findById(1L)).thenReturn(Optional.of(carexist));
        when(carRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        Optional<Car> updatecar = carService.updateCar(1L, new Car(null, "Lada", "black", 1000000.0, 1L));
        assertEquals("Lada",updatecar.get().getModel());

    }

    @Test
    void testDeleteUser() {
        when(carRepository.existsById(1L)).thenReturn(true);
        boolean d = carService.deleteCar(1L);
        assertEquals(true,d);
        verify(carRepository).deleteById(1L);
    }

    @Test
    void testGetCarById_Found() {
        Car car = new Car(1L, "BMW", "black", 5000000.0, 1L);

        when(carRepository.findById(1L)).thenReturn(Optional.of(car));

        Optional<Car> result = carService.getCarById(1L);

        assertNotNull(result);
        assertEquals("BMW", result.get().getModel());
        verify(carRepository).findById(1L);
    }

    @Test
    void testGetAllCars() {
        Car car1 = new Car(1L, "BMW", "black", 5000000.0, 1L);
        Car car2 = new Car(2L, "Honda", "black", 3000000.0, 1L);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Car> carPage = new PageImpl<>(Arrays.asList(car1, car2), pageable, 2);

        when(carRepository.findAll(pageable)).thenReturn(carPage);

        Page<Car> result = carService.getAllCars(pageable);

        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        assertEquals("BMW", result.getContent().get(0).getModel());
        assertEquals("Honda", result.getContent().get(1).getModel());
        verify(carRepository).findAll(pageable);
    }


}

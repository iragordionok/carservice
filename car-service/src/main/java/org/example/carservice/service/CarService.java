package org.example.carservice.service;

import com.example.userclient.dto.UserWithCarsDTO;
import org.example.carservice.model.Car;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface CarService {
    Car createCar(Car car);
    Optional<Car> updateCar(Long id, Car car);
    boolean deleteCar(Long id);
    Page<Car> getAllCars(Pageable pageable);
    Optional<Car> getCarById(Long id);
    List<Car> getCarsByUserId(Long userId);
    UserWithCarsDTO getCarWithUser(Long carId);
}

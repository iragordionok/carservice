package org.example.carservice.service.impl;

import com.example.userclient.controller.UserClient;
import com.example.userclient.dto.UserDTO;
import com.example.userclient.dto.UserWithCarsDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.carservice.mapper.CarMapper;
import org.example.carservice.model.Car;
import org.example.carservice.repository.CarRepository;
import org.example.carservice.service.CarService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class CarServiceImpl implements CarService {

    private final CarRepository carRepository;
    private final CarMapper carMapper;
    private final UserClient userClient;

    @Transactional
    public Car createCar(Car car) {
        return carRepository.save(car);
    }

    public Optional<Car> getCarById(Long id) {
        return carRepository.findById(id);
    }

    @Transactional
    public Optional<Car> updateCar(Long id, Car car) {
        return carRepository.findById(id)
                .map(existingCar -> {
                    existingCar.setModel(car.getModel());
                    existingCar.setColor(car.getColor());
                    existingCar.setPrice(car.getPrice());
                    return carRepository.save(existingCar);
                });
    }

    @Transactional
    public boolean  deleteCar(Long id) {
        if (carRepository.existsById(id)) {
            carRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public List<Car> getCarsByUserId(Long userId) {
        return carRepository.findByUserId(userId);
    }
    public Page<Car> getAllCars(Pageable pageable) {
        return carRepository.findAll(pageable);
    }

    public UserWithCarsDTO getCarWithUser(Long carId) {
        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new RuntimeException("Car not found with id: " + carId));

        UserDTO user = userClient.getUserById(car.getUserId());

        return carMapper.toCarWithUserDTO(car, user);
    }
}

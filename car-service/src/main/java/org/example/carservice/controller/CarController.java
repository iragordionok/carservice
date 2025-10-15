package org.example.carservice.controller;

import com.example.client.dto.CarWithUserDTO;
import com.example.client.dto.UserInfoDTO;
import com.example.userclient.controller.UserClient;
import com.example.userclient.dto.UserDTO;
import com.example.userclient.dto.UserWithCarsDTO;
import lombok.RequiredArgsConstructor;
import com.example.client.api.ApiApi;
import com.example.client.dto.CarDTO;
import org.example.carservice.mapper.CarMapper;
import org.example.carservice.model.Car;
import org.example.carservice.service.CarService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
public class CarController implements ApiApi {

    private final CarService carService;
    private final CarMapper carMapper;
    private final UserClient userClient;

    @Override
    public ResponseEntity<List<CarDTO>> getAllCars() {
        Page<Car> carsPage = carService.getAllCars(PageRequest.of(0, 100));
        List<CarDTO> carDTOs = carsPage.getContent().stream()
                .map(carMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(carDTOs);
    }

    @Override
    public ResponseEntity<CarDTO> createCar(CarDTO carDTO) {
        Car createdCar = carService.createCar(carMapper.toEntity(carDTO));
        return ResponseEntity.status(201).body(carMapper.toDTO(createdCar));
    }

    @Override
    public ResponseEntity<CarDTO> getCarById(Long id) {
        return carService.getCarById(id.longValue())
                .map(carMapper::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    @Override
    public ResponseEntity<List<CarDTO>> getCarsByUserId(Long userId) {
        System.out.println("=== Getting cars for user ID: " + userId + " ===");

        List<Car> cars = carService.getCarsByUserId(userId);
        List<CarDTO> carDTOs = cars.stream()
                .map(carMapper::toDTO)
                .collect(Collectors.toList());

        System.out.println("Found " + carDTOs.size() + " cars for user " + userId);
        return ResponseEntity.ok(carDTOs);
    }

    @Override
    public ResponseEntity<CarWithUserDTO> getCarWithUser(Long id) {
        Car car = carService.getCarById(id)
                .orElseThrow(() -> new RuntimeException("Car not found with id " + id));

        try {
            UserDTO userDTO = userClient.getUserById(car.getUserId());
            UserInfoDTO userInfo = new UserInfoDTO();
            userInfo.setId(userDTO.getId());
            userInfo.setName(userDTO.getName());
            userInfo.setEmail(userDTO.getEmail());


            CarWithUserDTO result = new CarWithUserDTO();
            result.setId(car.getId());
            result.setModel(car.getModel());
            result.setColor(car.getColor());
            result.setPrice(car.getPrice());
            result.setUserInfo(userInfo);

            return ResponseEntity.ok(result);
        }
        catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

}

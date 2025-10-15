package org.example.carservice.mapper;

import com.example.client.dto.CarDTO;
import com.example.client.dto.UserInfoDTO;
import com.example.userclient.dto.UserDTO;
import com.example.userclient.dto.UserWithCarsDTO;
import org.example.carservice.model.Car;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CarMapper {
    public CarDTO toDTO(Car car) {
        if (car == null) return null;
        CarDTO dto = new CarDTO();
        dto.setId(car.getId());
        dto.setModel(car.getModel());
        dto.setColor(car.getColor());
        dto.setPrice(car.getPrice());
        dto.setUserId(car.getUserId());
        return dto;
    }

    public Car toEntity(CarDTO carDTO) {
        if (carDTO == null) return null;
        Car car = new Car();
        car.setModel(carDTO.getModel());
        car.setColor(carDTO.getColor());
        car.setPrice(carDTO.getPrice());
        car.setUserId(carDTO.getUserId());
        return car;
    }

    public UserWithCarsDTO toCarWithUserDTO(Car car, UserDTO userDTO) {
        if (car == null || userDTO == null) return null;

        CarDTO carDTO = new CarDTO();
        carDTO.setId(car.getId());
        carDTO.setModel(car.getModel());
        carDTO.setColor(car.getColor());
        carDTO.setPrice(car.getPrice());
        carDTO.setUserId(car.getUserId());

        UserWithCarsDTO dto = new UserWithCarsDTO();
        dto.setId(userDTO.getId());
        dto.setName(userDTO.getName());
        dto.setEmail(userDTO.getEmail());
        dto.setCars(List.of(carDTO));

        return dto;
    }
}

package edu.yeditepe.comp301.vehicle.service;

import edu.yeditepe.comp301.vehicle.dto.*;
import edu.yeditepe.comp301.vehicle.entity.*;
import edu.yeditepe.comp301.vehicle.exception.ResourceNotFoundException;
import edu.yeditepe.comp301.vehicle.repository.*;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class VehicleService {
    private final CustomerRepository customers;
    private final VehicleRepository vehicles;

    public VehicleService(CustomerRepository c, VehicleRepository v) {
        customers = c;
        vehicles = v;
    }

    public Customer registerCustomer(CustomerRequest r) {
        return customers.save(new Customer(r.fullName(), r.email(), r.phone()));
    }

    public Vehicle registerVehicle(Long customerId, VehicleRequest r) {
        Customer c = customers.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + customerId));
        return vehicles.save(new Vehicle(r.plateNumber(), r.brand(), r.model(), r.productionYear(), c));
    }

    public List<Vehicle> getCustomerVehicles(Long customerId) {
        if (!customers.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found: " + customerId);
        }
        return vehicles.findByCustomerId(customerId);
    }
}
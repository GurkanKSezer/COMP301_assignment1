package edu.yeditepe.comp301.vehicle.service;

import edu.yeditepe.comp301.vehicle.client.PartsInventoryClient;
import edu.yeditepe.comp301.vehicle.client.PartsInventoryClient.AvailabilityResponse;
import edu.yeditepe.comp301.vehicle.client.PartsInventoryClient.PartResponse;
import edu.yeditepe.comp301.vehicle.exception.PartUnavailableException;
import edu.yeditepe.comp301.vehicle.dto.AppointmentRequest;
import edu.yeditepe.comp301.vehicle.dto.AppointmentResponse;
import edu.yeditepe.comp301.vehicle.entity.*;
import edu.yeditepe.comp301.vehicle.exception.BusinessRuleException;
import edu.yeditepe.comp301.vehicle.exception.ResourceNotFoundException;
import edu.yeditepe.comp301.vehicle.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class AppointmentService {
    private final CustomerRepository customers;
    private final VehicleRepository vehicles;
    private final ServiceAppointmentRepository appointments;
    private final PartsInventoryClient inventory;

    public AppointmentService(CustomerRepository c, VehicleRepository v, ServiceAppointmentRepository a, PartsInventoryClient i) {
        customers = c;
        vehicles = v;
        appointments = a;
        inventory = i;
    }
    // TODO: create/retrieve appointment,
    @Transactional
    public AppointmentResponse createAppointment(AppointmentRequest request) {
        Customer customer = customers.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + request.customerId()));
        Vehicle vehicle = vehicles.findById(request.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found: " + request.vehicleId()));

        if (!vehicle.getCustomer().getId().equals(customer.getId())) {
            throw new BusinessRuleException("Vehicle " + vehicle.getId() + " does not belong to customer " + customer.getId());
        }

        ServiceAppointment appointment = new ServiceAppointment(request.appointmentDate(), "SCHEDULED", customer, vehicle);
        BigDecimal total = BigDecimal.ZERO;

        for(AppointmentRequest.ItemRequest item : request.items()) {
            PartResponse part = inventory.getPart(item.partId());
            AvailabilityResponse availability = inventory.checkAvailability(item.partId(), item.quantity());
            if(!availability.available()) {
                throw new PartUnavailableException(item.partId(), item.quantity(), availability.availableQuantity());
            }
            BigDecimal subtotal = part.unitPrice().multiply(BigDecimal.valueOf(item.quantity()));
            total = total.add(subtotal);
            appointment.addItem(new AppointmentItem(item.description(), item.partId(), item.quantity(), part.unitPrice()));
        }
        appointment.setEstimatedTotal(total);
        return AppointmentResponse.from(appointments.save(appointment));
    }

    @Transactional(readOnly = true)
    public AppointmentResponse getAppointment(Long id) {
        ServiceAppointment a = appointments.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found: " + id));
        return AppointmentResponse.from(a);
    }
    //  validate customer/vehicle ownership,
    @Transactional(readOnly = true)
    public List<AppointmentResponse> byCustomer(Long customerId) {
        if (!customers.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found: " + customerId);
        }
        return appointments.findByCustomerIdJpql(customerId).stream().map(AppointmentResponse::from).toList();
    }
    //  check every part remotely,
    @Transactional(readOnly = true)
    public List<AppointmentResponse> byVehicle(Long vehicleId) {
        if (!vehicles.existsById(vehicleId)) {
            throw new ResourceNotFoundException("Vehicle not found: " + vehicleId);
        }
        return appointments.findByVehicleOrdered(vehicleId).stream().map(AppointmentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> byStatusAfter(String status, LocalDate after) {
        return appointments.findByStatusAndDateAfter(status, after).stream().map(AppointmentResponse::from).toList();
    }
    //  calculate server-side totals and persist only if all stock checks pass.
    public BigDecimal totalForCustomer(Long customerId) {
        if (!customers.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found: " + customerId);
        }
        return appointments.totalByCustomer(customerId);
    }
}

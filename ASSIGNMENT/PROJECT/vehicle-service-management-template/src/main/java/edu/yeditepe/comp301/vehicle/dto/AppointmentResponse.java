package edu.yeditepe.comp301.vehicle.dto;

import edu.yeditepe.comp301.vehicle.entity.AppointmentItem;
import edu.yeditepe.comp301.vehicle.entity.ServiceAppointment;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record AppointmentResponse(
        Long id,
        LocalDate appointmentDate,
        String status,
        BigDecimal estimatedTotal,
        Long customerId,
        String customerName,
        Long vehicleId,
        String plateNumber,
        List<ItemResponse> items) {
    public record ItemResponse(Long id, String description, Long partId, Integer quantity, BigDecimal unitPrice,
                               BigDecimal subtotal) {
        public static ItemResponse from(AppointmentItem item) {
            BigDecimal subtotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            return new ItemResponse(item.getId(), item.getDescription(), item.getPartId(), item.getQuantity(), item.getUnitPrice(), subtotal);

        }
    }

    public static AppointmentResponse from(ServiceAppointment a) {
        List<ItemResponse> items = a.getItems().stream().map(ItemResponse::from).toList();
        return new AppointmentResponse(a.getId(),
                a.getAppointmentDate(), a.getStatus(), a.getEstimatedTotal(),
                a.getCustomer().getId(),
                a.getCustomer().getFullName(),
                a.getVehicle().getId(),
                a.getVehicle().getPlateNumber(),
                items);
    }
}


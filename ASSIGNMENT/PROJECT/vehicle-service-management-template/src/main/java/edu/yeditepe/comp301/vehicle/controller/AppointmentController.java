package edu.yeditepe.comp301.vehicle.controller;

import edu.yeditepe.comp301.vehicle.dto.AppointmentRequest;
import edu.yeditepe.comp301.vehicle.dto.AppointmentResponse;
import edu.yeditepe.comp301.vehicle.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;
import java.math.*;

@RestController
@RequestMapping("/api")
public class AppointmentController {
    private final AppointmentService s;

    public AppointmentController(AppointmentService s) {
        this.s = s;
    }
@PostMapping("/appointments")
@ResponseStatus(HttpStatus.CREATED)
public AppointmentResponse create(@Valid @RequestBody AppointmentRequest request) {
    return s.createAppointment(request);
    }
@GetMapping("/appointments/{id}")
public AppointmentResponse get(@PathVariable Long id) {
        return s.getAppointment(id);
}
@GetMapping("/appointments")
public List<AppointmentResponse> byStatusAfter(@RequestParam String status,
                                               @RequestParam
                                               @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                                               LocalDate after) {
    return s.byStatusAfter(status , after);
    }
@GetMapping("/customers/{id}/appointments")
public List<AppointmentResponse> customer(@PathVariable Long id) {
    return s.byCustomer(id);
}
@GetMapping("/vehicles/{id}/appointments")
public List<AppointmentResponse> vehicle(@PathVariable Long id) {
    return s.byVehicle(id);
}
@GetMapping("/customers/{id}/appointments/total")
public BigDecimal total(@PathVariable Long id) {
    return s.totalForCustomer(id);
 }
}
// TODO: POST /appointments and GET /appointments/{id}
// @GetMapping("/customers/{id}/appointments")
// public List<ServiceAppointment> customer(@PathVariable Long id){
// return s.byCustomer(id);
// }
// @GetMapping("/vehicles/{id}/appointments")
// public List<ServiceAppointment> vehicle(@PathVariable Long id){
// return s.byVehicle(id);
// }
// @GetMapping("/customers/{id}/appointments/total")
// public BigDecimal total(@PathVariable Long id){
// return s.totalForCustomer(id);
// }
// }
package edu.yeditepe.comp301.vehicle.dto;

import java.time.LocalDateTime;

public record ErrorResponse (LocalDateTime timestamp, int status, String error, String message){
}

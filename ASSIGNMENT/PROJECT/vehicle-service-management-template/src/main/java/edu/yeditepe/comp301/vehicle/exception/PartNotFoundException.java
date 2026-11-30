package edu.yeditepe.comp301.vehicle.exception;

public class PartNotFoundException extends ResourceNotFoundException {
    public PartNotFoundException(Long partId) {
        super("Part not found: " + partId);
    }
}

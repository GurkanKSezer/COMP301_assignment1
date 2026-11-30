package edu.yeditepe.comp301.vehicle.exception;

public class PartUnavailableException extends RuntimeException {
    public PartUnavailableException(Long partId, int requested, int availabe) {
        super("Part " + partId + " is not available: requested " + requested + " in stock " + availabe);
    }
}

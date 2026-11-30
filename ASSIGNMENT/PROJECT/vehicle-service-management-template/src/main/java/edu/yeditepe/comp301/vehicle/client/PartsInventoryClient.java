package edu.yeditepe.comp301.vehicle.client;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestClient;
import edu.yeditepe.comp301.vehicle.exception.InventoryServiceUnavailableException;
import edu.yeditepe.comp301.vehicle.exception.PartNotFoundException;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.math.*;

@Component
public class PartsInventoryClient {
    private final RestClient client;

    public PartsInventoryClient(RestClient.Builder builder, @Value("${parts.inventory.base-url}") String baseUrl) {
        this.client = builder.baseUrl(baseUrl).build();
    }
    public PartResponse getPart(Long partId) {
        try {
            return client.get()
                    .uri("/api/parts/{id}" , partId)
                    .retrieve()
                    .body(PartResponse.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new PartNotFoundException(partId);
        } catch (ResourceAccessException | HttpServerErrorException e) {
            throw new InventoryServiceUnavailableException("Parts Inventory Service is unavailable", e);
        }
    }
    public AvailabilityResponse checkAvailability(Long partId, int quantity) {
        try { return client.get()
                .uri("/api/parts/{id}/availability?quantity={q}"
                        ,partId
                        ,quantity)
                .retrieve()
                .body(AvailabilityResponse.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new PartNotFoundException(partId);
        } catch (ResourceAccessException | HttpServerErrorException e) {
            throw new InventoryServiceUnavailableException("Parts Inventory Service is unavailable" ,e);
        }
    }
    public record PartResponse(Long id, String partName, BigDecimal unitPrice, int availableQuantity) {}
    public record AvailabilityResponse(Long partId, int requestedQuantity, int availableQuantity, boolean available) {}
}
// TODO: synchronous getPart(id) and checkAvailability(id, quantity) calls.
// public record PartResponse(Long id,String partName,BigDecimal unitPrice,int availableQuantity){}
// public record AvailabilityResponse(Long partId,int requestedQuantity,int availableQuantity,boolean available){}
// }

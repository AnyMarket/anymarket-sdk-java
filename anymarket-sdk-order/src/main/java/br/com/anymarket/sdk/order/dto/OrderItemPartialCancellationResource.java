package br.com.anymarket.sdk.order.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.base.MoreObjects;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderItemPartialCancellationResource {

    @JsonProperty("quantity")
    private BigDecimal quantity;

    @JsonProperty("reason")
    private OrderCancellationCode reason;

    /**
     * Chave de idempotência opcional, com até 100 caracteres. Com ela, repetir o mesmo PUT (retry após timeout) não
     * cancela de novo; sem ela, cada requisição é um novo cancelamento.
     */
    @JsonProperty("eventId")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String eventId;

    public OrderItemPartialCancellationResource() {
    }

    public OrderItemPartialCancellationResource(BigDecimal quantity, OrderCancellationCode reason) {
        this.quantity = quantity;
        this.reason = reason;
    }

    public OrderItemPartialCancellationResource(BigDecimal quantity, OrderCancellationCode reason, String eventId) {
        this(quantity, reason);
        this.eventId = eventId;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public OrderCancellationCode getReason() {
        return reason;
    }

    public void setReason(OrderCancellationCode reason) {
        this.reason = reason;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this)
            .add("quantity", quantity)
            .add("reason", reason)
            .add("eventId", eventId)
            .toString();
    }
}

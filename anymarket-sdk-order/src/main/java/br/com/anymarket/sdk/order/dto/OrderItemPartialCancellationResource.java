package br.com.anymarket.sdk.order.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.base.MoreObjects;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderItemPartialCancellationResource {

    @JsonProperty("quantity")
    private BigDecimal quantity;

    @JsonProperty("reason")
    private OrderCancellationCode reason;

    public OrderItemPartialCancellationResource() {
    }

    public OrderItemPartialCancellationResource(BigDecimal quantity, OrderCancellationCode reason) {
        this.quantity = quantity;
        this.reason = reason;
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

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this)
            .add("quantity", quantity)
            .add("reason", reason)
            .toString();
    }
}

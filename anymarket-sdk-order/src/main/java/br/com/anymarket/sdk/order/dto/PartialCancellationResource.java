package br.com.anymarket.sdk.order.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.base.MoreObjects;

/**
 * Base comum do pedido de cancelamento parcial no {@code PUT /orders/{id}}: o que vale para item
 * ({@link OrderItemPartialCancellationResource}) e para pacote
 * ({@link br.com.anymarket.sdk.order.dto.packages.OrderPackagePartialCancellationResource}).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class PartialCancellationResource {

    @JsonProperty("reason")
    private OrderCancellationCode reason;

    public PartialCancellationResource() {
    }

    public PartialCancellationResource(OrderCancellationCode reason) {
        this.reason = reason;
    }

    public OrderCancellationCode getReason() {
        return reason;
    }

    public void setReason(OrderCancellationCode reason) {
        this.reason = reason;
    }

    protected MoreObjects.ToStringHelper toStringHelper() {
        return MoreObjects.toStringHelper(this).add("reason", reason);
    }

    @Override
    public String toString() {
        return toStringHelper().toString();
    }
}

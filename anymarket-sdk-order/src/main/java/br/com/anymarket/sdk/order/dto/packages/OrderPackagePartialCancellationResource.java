package br.com.anymarket.sdk.order.dto.packages;

import br.com.anymarket.sdk.order.dto.OrderCancellationCode;
import br.com.anymarket.sdk.order.dto.PartialCancellationResource;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Cancelamento de um pacote ainda não faturado, enviado no pacote de {@code packages} a cancelar
 * ({@link br.com.anymarket.sdk.order.OrderService#cancelPackages}); o status não é necessário. O pacote inteiro é
 * cancelado, então só o motivo é informado.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderPackagePartialCancellationResource extends PartialCancellationResource {

    public OrderPackagePartialCancellationResource() {
    }

    public OrderPackagePartialCancellationResource(OrderCancellationCode reason) {
        super(reason);
    }
}

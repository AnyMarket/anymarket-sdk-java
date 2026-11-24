package br.com.anymarket.sdk.order.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class OrderItemPartialCancellationResourceTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    public void should_set_and_get_partial_cancellation_fields() {
        OrderItemPartialCancellationResource resource = new OrderItemPartialCancellationResource();
        resource.setQuantity(BigDecimal.ONE);
        resource.setReason(OrderCancellationCode.WITHOUT_STOCK);

        assertEquals(BigDecimal.ONE, resource.getQuantity());
        assertEquals(OrderCancellationCode.WITHOUT_STOCK, resource.getReason());
    }

    @Test
    public void should_start_empty_with_default_constructor() {
        OrderItemPartialCancellationResource resource = new OrderItemPartialCancellationResource();

        assertNull(resource.getQuantity());
        assertNull(resource.getReason());
    }

    @Test
    public void should_describe_quantity_and_reason_in_to_string() {
        OrderItemPartialCancellationResource resource =
            new OrderItemPartialCancellationResource(new BigDecimal("2"), OrderCancellationCode.WITHOUT_STOCK);

        String text = resource.toString();

        assertTrue(text.contains("quantity=2"));
        assertTrue(text.contains("reason=WITHOUT_STOCK"));
    }

    @Test
    public void should_read_quantity_and_reason_from_json() throws Exception {
        OrderItemPartialCancellationResource resource = mapper.readValue(
            "{\"quantity\":3,\"reason\":\"WITHOUT_STOCK\",\"unknown\":true}",
            OrderItemPartialCancellationResource.class);

        assertEquals(0, new BigDecimal("3").compareTo(resource.getQuantity()));
        assertEquals(OrderCancellationCode.WITHOUT_STOCK, resource.getReason());
    }

    @Test
    public void should_send_event_id_only_when_informed() throws Exception {
        String withKey = mapper.writeValueAsString(
            new OrderItemPartialCancellationResource(BigDecimal.ONE, OrderCancellationCode.WITHOUT_STOCK, "erp-123"));
        OrderItemPartialCancellationResource read = mapper.readValue(withKey, OrderItemPartialCancellationResource.class);

        assertTrue(withKey.contains("\"eventId\":\"erp-123\""));
        assertEquals("erp-123", read.getEventId());
        assertNull(new OrderItemPartialCancellationResource(BigDecimal.ONE, OrderCancellationCode.WITHOUT_STOCK)
            .getEventId());
    }

    @Test
    public void should_omit_event_id_from_json_when_absent() throws Exception {
        String json = mapper.writeValueAsString(
            new OrderItemPartialCancellationResource(BigDecimal.ONE, OrderCancellationCode.WITHOUT_STOCK));

        assertTrue(!json.contains("eventId"));
    }
}

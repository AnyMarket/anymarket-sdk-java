package br.com.anymarket.sdk.order.dto;

import br.com.anymarket.sdk.http.Mapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class OrderPartialCancellationReadTest {

    private static final String CANCELED_AT = "2026-11-18T08:06:40-03:00";
    private static final String ORDER_JSON = "{\"id\":123,\"hasPartialCancellation\":true,\"items\":[{\"orderItemId\":10,"
        + "\"cancellationItemMetadata\":[{\"type\":\"PARTIAL_CANCELLATION\",\"quantity\":1,\"reason\":\"OUT_OF_STOCK\","
        + "\"canceledAt\":\"" + CANCELED_AT + "\",\"origin\":\"SELLER\"},{\"type\":\"PARTIAL_CANCELLATION\",\"quantity\":2,"
        + "\"reason\":\"Comprador desistiu\",\"canceledAt\":\"" + CANCELED_AT + "\",\"origin\":\"MARKETPLACE\"}]},"
        + "{\"orderItemId\":11}]}";

    private final ObjectMapper sdkMapper = Mapper.get();

    @Test
    public void should_read_partial_cancellation_from_the_order_query() throws Exception {
        Order order = sdkMapper.readValue(ORDER_JSON, Order.class);

        assertTrue(order.isHasPartialCancellation());
        CancellationItemMetadata first = order.getItems().get(0).getCancellationItemMetadata().get(0);
        assertEquals("PARTIAL_CANCELLATION", first.getType());
        assertEquals(0, BigDecimal.ONE.compareTo(first.getQuantity()));
        assertEquals("OUT_OF_STOCK", first.getReason());
        assertEquals("SELLER", first.getOrigin());
        assertEquals(Date.from(OffsetDateTime.parse(CANCELED_AT).toInstant()), first.getCanceledAt());
        assertEquals("MARKETPLACE", order.getItems().get(0).getCancellationItemMetadata().get(1).getOrigin());
        assertNull(order.getItems().get(1).getCancellationItemMetadata());
    }

    @Test
    public void should_read_order_without_the_new_fields() throws Exception {
        Order order = sdkMapper.readValue("{\"id\":123,\"items\":[{\"orderItemId\":10}]}", Order.class);

        assertFalse(order.isHasPartialCancellation());
        assertNull(order.getItems().get(0).getCancellationItemMetadata());
    }

    @Test
    public void should_ignore_unknown_fields_inside_the_cancellation() throws Exception {
        CancellationItemMetadata metadata = sdkMapper.readValue(
            "{\"type\":\"PARTIAL_CANCELLATION\",\"quantity\":1,\"campoNovo\":\"x\"}", CancellationItemMetadata.class);

        assertEquals("PARTIAL_CANCELLATION", metadata.getType());
    }

    @Test
    public void should_never_send_the_cancellation_history_back_on_put() throws Exception {
        Order order = sdkMapper.readValue(ORDER_JSON, Order.class);

        String body = sdkMapper.writeValueAsString(order);

        assertFalse(body, body.contains("cancellationItemMetadata"));
    }

    @Test
    public void should_never_send_the_cancellation_history_with_a_plain_object_mapper() throws Exception {
        OrderItemResource item = new OrderItemResource();
        item.setCancellationItemMetadata(Collections.singletonList(
            new CancellationItemMetadata("PARTIAL_CANCELLATION", BigDecimal.ONE, "OUT_OF_STOCK", null, "SELLER")));

        assertFalse(new ObjectMapper().writeValueAsString(item).contains("cancellationItemMetadata"));
    }
}

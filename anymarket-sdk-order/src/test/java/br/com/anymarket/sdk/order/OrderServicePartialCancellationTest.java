package br.com.anymarket.sdk.order;

import br.com.anymarket.sdk.http.Response;
import br.com.anymarket.sdk.http.headers.IntegrationHeader;
import br.com.anymarket.sdk.http.headers.ModuleOriginHeader;
import br.com.anymarket.sdk.http.restdsl.AnyMarketRestDSL;
import br.com.anymarket.sdk.http.restdsl.RestRequestWithBody;
import br.com.anymarket.sdk.order.dto.Order;
import br.com.anymarket.sdk.order.dto.OrderCancellationCode;
import br.com.anymarket.sdk.order.dto.OrderItemPartialCancellationResource;
import br.com.anymarket.sdk.order.dto.OrderItemResource;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class OrderServicePartialCancellationTest {

    private static final String API_ENDPOINT = "http://hom-api.anymarket.com.br/v2";

    private OrderService service;

    @Before
    public void setUp() {
        service = new OrderService(API_ENDPOINT, "ORIGIN");
    }

    @Test
    public void should_put_only_the_items_to_cancel_on_the_order_endpoint() {
        Order returned = mock(Order.class);
        List<OrderItemResource> items = Arrays.asList(item(10L, "1"), item(11L, "2"));

        try (MockedStatic<AnyMarketRestDSL> dsl = Mockito.mockStatic(AnyMarketRestDSL.class)) {
            RestRequestWithBody mockPut = mock(RestRequestWithBody.class);
            dsl.when(() -> AnyMarketRestDSL.put(API_ENDPOINT + "/orders/{id}")).thenReturn(mockPut);
            when(mockPut.body(any())).thenReturn(mockPut);
            when(mockPut.headers(any(IntegrationHeader[].class))).thenReturn(mockPut);
            when(mockPut.routeParam(anyString(), anyString())).thenReturn(mockPut);
            Response response = mock(Response.class);
            when(response.to(Order.class)).thenReturn(returned);
            when(mockPut.getResponse()).thenReturn(response);

            Order result = service.cancelItemsPartially(123L, items, new ModuleOriginHeader("TEST"));

            assertSame(returned, result);
            verify(mockPut).routeParam("id", "123");
            ArgumentCaptor<Object> body = ArgumentCaptor.forClass(Object.class);
            verify(mockPut).body(body.capture());
            assertEquals(Collections.singletonMap("items", items), body.getValue());
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    public void should_serialize_only_items_with_partial_cancellation_and_without_order_fields() throws Exception {
        String json = new ObjectMapper().writeValueAsString(Collections.singletonMap("items",
            Collections.singletonList(item(10L, "1"))));

        Map<String, Object> parsed = new ObjectMapper().readValue(json, Map.class);
        assertEquals(Collections.singleton("items"), parsed.keySet());
        Map<String, Object> item = ((List<Map<String, Object>>) parsed.get("items")).get(0);
        assertEquals(10, item.get("orderItemId"));
        Map<String, Object> partial = (Map<String, Object>) item.get("partialCancellation");
        assertEquals(1, partial.get("quantity"));
        assertEquals("OUT_OF_STOCK", partial.get("reason"));
    }

    @Test
    public void should_not_send_partial_cancellation_when_absent() throws Exception {
        OrderItemResource item = new OrderItemResource();
        item.setOrderItemId(10L);

        assertFalse(new ObjectMapper().writeValueAsString(item).contains("partialCancellation"));
    }

    @Test
    public void should_read_order_item_ignoring_partial_cancellation_absence() throws Exception {
        OrderItemResource item = new ObjectMapper().readValue("{\"orderItemId\":10}", OrderItemResource.class);

        assertEquals(Long.valueOf(10L), item.getOrderItemId());
        assertTrue(item.getPartialCancellation() == null);
    }

    @Test(expected = NullPointerException.class)
    public void should_require_order_id() {
        service.cancelItemsPartially(null, Collections.singletonList(item(10L, "1")));
    }

    @Test(expected = IllegalArgumentException.class)
    public void should_require_items() {
        service.cancelItemsPartially(123L, Collections.emptyList());
    }

    @Test(expected = IllegalArgumentException.class)
    public void should_require_partial_cancellation_on_every_item() {
        OrderItemResource plain = new OrderItemResource();
        plain.setOrderItemId(11L);
        service.cancelItemsPartially(123L, Arrays.asList(item(10L, "1"), plain));
    }

    private static OrderItemResource item(Long id, String quantity) {
        OrderItemResource item = new OrderItemResource();
        item.setOrderItemId(id);
        item.setPartialCancellation(new OrderItemPartialCancellationResource(new BigDecimal(quantity), OrderCancellationCode.OUT_OF_STOCK));
        return item;
    }
}

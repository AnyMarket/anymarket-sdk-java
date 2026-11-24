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
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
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
    public void should_put_the_whole_order_so_partner_fields_are_kept() {
        Order returned = mock(Order.class);
        Order order = order(item(10L, "1"), plain(11L));

        try (MockedStatic<AnyMarketRestDSL> dsl = Mockito.mockStatic(AnyMarketRestDSL.class)) {
            RestRequestWithBody mockPut = mock(RestRequestWithBody.class);
            dsl.when(() -> AnyMarketRestDSL.put(API_ENDPOINT + "/orders/{id}")).thenReturn(mockPut);
            when(mockPut.body(any())).thenReturn(mockPut);
            when(mockPut.headers(any(IntegrationHeader[].class))).thenReturn(mockPut);
            when(mockPut.routeParam(anyString(), anyString())).thenReturn(mockPut);
            Response response = mock(Response.class);
            when(response.to(Order.class)).thenReturn(returned);
            when(mockPut.getResponse()).thenReturn(response);

            Order result = service.cancelItemsPartially(order, new ModuleOriginHeader("TEST"));

            assertSame(returned, result);
            verify(mockPut).routeParam("id", "123");
            verify(mockPut).body(order);
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    public void should_serialize_partner_fields_and_partial_cancellation_only_on_the_items_to_cancel() throws Exception {
        String json = new ObjectMapper().writeValueAsString(order(item(10L, "1"), plain(11L)));

        Map<String, Object> parsed = new ObjectMapper().readValue(json, Map.class);
        assertEquals("ERP-1", parsed.get("partnerId"));
        assertEquals("NUM-1", parsed.get("partnerNumber"));
        List<Map<String, Object>> items = (List<Map<String, Object>>) parsed.get("items");
        Map<String, Object> partial = (Map<String, Object>) items.get(0).get("partialCancellation");
        assertEquals(1, partial.get("quantity"));
        assertEquals("OUT_OF_STOCK", partial.get("reason"));
        assertFalse(items.get(1).containsKey("partialCancellation"));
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
        assertNull(item.getPartialCancellation());
    }

    @Test(expected = NullPointerException.class)
    public void should_require_order() {
        service.cancelItemsPartially(null);
    }

    @Test(expected = NullPointerException.class)
    public void should_require_order_id() {
        Order order = order(item(10L, "1"));
        order.setId(null);
        service.cancelItemsPartially(order);
    }

    @Test(expected = IllegalArgumentException.class)
    public void should_require_at_least_one_item_with_partial_cancellation() {
        service.cancelItemsPartially(order(plain(10L), plain(11L)));
    }

    private static Order order(OrderItemResource... items) {
        Order order = new Order();
        order.setId(123L);
        order.setPartnerId("ERP-1");
        order.setPartnerNumber("NUM-1");
        order.setItems(Arrays.asList(items));
        return order;
    }

    private static OrderItemResource plain(Long id) {
        OrderItemResource item = new OrderItemResource();
        item.setOrderItemId(id);
        return item;
    }

    private static OrderItemResource item(Long id, String quantity) {
        OrderItemResource item = new OrderItemResource();
        item.setOrderItemId(id);
        item.setPartialCancellation(new OrderItemPartialCancellationResource(new BigDecimal(quantity), OrderCancellationCode.OUT_OF_STOCK));
        return item;
    }
}

package br.com.anymarket.sdk.order;

import br.com.anymarket.sdk.http.Response;
import br.com.anymarket.sdk.http.headers.IntegrationHeader;
import br.com.anymarket.sdk.http.headers.ModuleOriginHeader;
import br.com.anymarket.sdk.http.restdsl.AnyMarketRestDSL;
import br.com.anymarket.sdk.http.restdsl.RestRequestWithBody;
import br.com.anymarket.sdk.order.dto.Order;
import br.com.anymarket.sdk.order.dto.OrderCancellationCode;
import br.com.anymarket.sdk.order.dto.OrderItemPartialCancellationResource;
import br.com.anymarket.sdk.order.dto.packages.OrderPackagePartialCancellationResource;
import br.com.anymarket.sdk.order.dto.packages.OrderPackageResourceTrackingCode;
import br.com.anymarket.sdk.order.dto.packages.OrderPackageUnit;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class OrderServicePackageCancellationTest {

    private static final String API_ENDPOINT = "http://hom-api.anymarket.com.br/v2";
    private static final Long ORDER_ID = 123L;
    private static final UUID PACKAGE_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID PACKAGE_2 = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final String CANCELLATION_JSON = "{\"type\":\"PARTIAL_CANCELLATION\",\"reason\":\"OUT_OF_STOCK\","
        + "\"canceledAt\":\"2026-11-18T11:06:40.000Z\",\"origin\":\"ERP\"}";

    private final ObjectMapper objectMapper = new ObjectMapper();
    private OrderService service;

    @Before
    public void setUp() {
        service = new OrderService(API_ENDPOINT, "ORIGIN");
    }

    private static OrderPackageResourceTrackingCode cancel(UUID id) {
        return OrderPackageResourceTrackingCode.builder()
            .packageItemId(id)
            .partialCancellation(new OrderPackagePartialCancellationResource(OrderCancellationCode.OUT_OF_STOCK))
            .build();
    }

    private static OrderPackageResourceTrackingCode keep(UUID id) {
        return OrderPackageResourceTrackingCode.builder().packageItemId(id).build();
    }

    private static Order order(Long id, OrderPackageResourceTrackingCode... packages) {
        Order order = new Order();
        order.setId(id);
        order.setPackages(Arrays.asList(packages));
        return order;
    }

    @Test
    public void should_put_the_order_with_the_marked_packages_when_cancelling_packages() {
        Order returned = mock(Order.class);
        Order order = order(ORDER_ID, keep(PACKAGE_1), cancel(PACKAGE_2));

        try (MockedStatic<AnyMarketRestDSL> dsl = Mockito.mockStatic(AnyMarketRestDSL.class)) {
            RestRequestWithBody mockPut = mock(RestRequestWithBody.class);
            dsl.when(() -> AnyMarketRestDSL.put(API_ENDPOINT + "/orders/{id}")).thenReturn(mockPut);
            when(mockPut.body(any())).thenReturn(mockPut);
            when(mockPut.headers(any(IntegrationHeader[].class))).thenReturn(mockPut);
            when(mockPut.routeParam(anyString(), anyString())).thenReturn(mockPut);
            Response response = mock(Response.class);
            when(response.to(Order.class)).thenReturn(returned);
            when(mockPut.getResponse()).thenReturn(response);

            Order result = service.cancelPackages(order, new ModuleOriginHeader("TEST"));

            assertSame(returned, result);
            verify(mockPut).routeParam("id", ORDER_ID.toString());
            verify(mockPut).body(order);
        }
    }

    @Test(expected = NullPointerException.class)
    public void should_refuse_when_order_has_no_id() {
        service.cancelPackages(order(null, cancel(PACKAGE_2)));
    }

    @Test(expected = NullPointerException.class)
    public void should_refuse_when_order_is_null() {
        service.cancelPackages(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void should_refuse_when_no_package_is_marked() {
        service.cancelPackages(order(ORDER_ID, keep(PACKAGE_1)));
    }

    @Test(expected = IllegalArgumentException.class)
    public void should_refuse_when_packages_are_absent() {
        Order order = new Order();
        order.setId(ORDER_ID);

        service.cancelPackages(order);
    }

    @Test
    public void should_send_the_marker_only_on_the_packages_to_cancel_when_serializing_the_order() throws Exception {
        JsonNode packages = objectMapper.readTree(objectMapper.writeValueAsString(order(ORDER_ID, keep(PACKAGE_1), cancel(PACKAGE_2))))
            .get("packages");

        assertFalse(packages.get(0).has("partialCancellation"));
        assertEquals(objectMapper.readTree("{\"reason\":\"OUT_OF_STOCK\"}"), packages.get(1).get("partialCancellation"));
        assertFalse(packages.get(1).has("cancellation"));
    }

    @Test
    public void should_keep_the_item_json_when_item_extends_the_common_base() throws Exception {
        JsonNode written = objectMapper.readTree(objectMapper.writeValueAsString(
            new OrderItemPartialCancellationResource(BigDecimal.ONE, OrderCancellationCode.OUT_OF_STOCK, "erp-123")));

        assertEquals(objectMapper.readTree("{\"quantity\":1,\"reason\":\"OUT_OF_STOCK\",\"eventId\":\"erp-123\"}"), written);
    }

    @Test
    public void should_read_the_cancellation_of_the_package_when_reading_the_order() throws Exception {
        Order order = objectMapper.readValue("{\"id\":" + ORDER_ID + ",\"packages\":[{\"packageItemId\":\"" + PACKAGE_2
            + "\",\"cancellation\":" + CANCELLATION_JSON + "}]}", Order.class);

        OrderPackageResourceTrackingCode pkg = order.getPackages().get(0);
        assertEquals("PARTIAL_CANCELLATION", pkg.getCancellation().getType());
        assertEquals("OUT_OF_STOCK", pkg.getCancellation().getReason());
        assertEquals(new Date(1795000000000L), pkg.getCancellation().getCanceledAt());
        assertEquals("ERP", pkg.getCancellation().getOrigin());
    }

    @Test
    public void should_read_the_cancellation_when_reading_the_packages_of_the_order() throws Exception {
        OrderPackageUnit unit = objectMapper.readValue(
            "{\"packageItemId\":\"" + PACKAGE_2 + "\",\"cancellation\":" + CANCELLATION_JSON + "}", OrderPackageUnit.class);

        assertEquals("OUT_OF_STOCK", unit.getCancellation().getReason());
    }

    @Test
    public void should_keep_the_cancellation_absent_when_package_was_not_canceled() throws Exception {
        OrderPackageUnit unit = objectMapper.readValue("{\"packageItemId\":\"" + PACKAGE_1 + "\"}", OrderPackageUnit.class);

        assertNull(unit.getCancellation());
    }
}

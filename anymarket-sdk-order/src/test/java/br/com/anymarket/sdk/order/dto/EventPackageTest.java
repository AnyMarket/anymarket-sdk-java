package br.com.anymarket.sdk.order.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class EventPackageTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    public void should_round_trip_every_event_by_name() throws Exception {
        for (EventPackage event : EventPackage.values()) {
            String json = mapper.writeValueAsString(event);

            assertEquals("\"" + event.name() + "\"", json);
            assertEquals(event, mapper.readValue(json, EventPackage.class));
        }
    }
}

package br.com.anymarket.sdk.order.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CancellationItemMetadata {

    @JsonProperty("type")
    private String type;

    @JsonProperty("quantity")
    private BigDecimal quantity;

    @JsonProperty("reason")
    private String reason;

    @JsonProperty("canceledAt")
    private Date canceledAt;

    @JsonProperty("origin")
    private String origin;
}

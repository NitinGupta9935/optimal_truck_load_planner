package com.guptanitin493.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.time.LocalDate;

@Data
@Getter
@Setter
public class Order {

    @NonNull
    private String id;

    @NonNull
    @JsonProperty("payout_cents")
    private long payoutCents;

    @NonNull
    @JsonProperty("weight_lbs")
    private long weightLbs;

    @NonNull
    @JsonProperty("volume_cuft")
    private long volumeCuft;

    @NonNull
    private String origin;

    @NonNull
    private String destination;

    @NonNull
    @JsonProperty("pickup_date")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate pickupDate;

    @NonNull
    @JsonProperty("delivery_date")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate deliveryDate;

    @NonNull
    @JsonProperty("is_hazmat")
    private boolean hazmat;
}

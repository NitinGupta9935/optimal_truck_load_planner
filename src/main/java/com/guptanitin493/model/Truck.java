package com.guptanitin493.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data
@ToString
@Getter
@Setter
public class Truck {

    @NonNull
    private String id;

    @NonNull
    @JsonProperty("max_weight_lbs")
    private long maxWeightLbs;

    @NonNull
    @JsonProperty("max_volume_cuft")
    private long maxVolumeCuft;
}

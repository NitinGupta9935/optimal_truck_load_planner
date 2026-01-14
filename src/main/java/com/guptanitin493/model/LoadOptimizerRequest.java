package com.guptanitin493.model;

import lombok.*;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Data
@ToString
@Getter
@Setter
public class LoadOptimizerRequest {

    @NonNull
    private Truck truck;

    @NonNull
    private List<Order> orders;
}

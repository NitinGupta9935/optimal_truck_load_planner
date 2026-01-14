package com.guptanitin493.service;

import com.guptanitin493.model.LoadOptimizerResponse;
import com.guptanitin493.model.LoadOptimizerRequest;
import com.guptanitin493.model.Order;
import javafx.util.Pair;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class LoadOptimizerServiceImpl implements LoadOptimizerService{
    @Override
    public LoadOptimizerResponse optimize(LoadOptimizerRequest request) {
        List<Order> hazmatOrders = getOrdersByCondition(request, true);
        List<Order> nonHazmatOrders = getOrdersByCondition(request, false);

        List<Order> optimalHazmatOrder = getOptimalOrders(hazmatOrders);
        List<Order> optimalNonHazmatOrder = getOptimalOrders(nonHazmatOrders);

        List<Order> optimalOrder = null;
        if (calTotalPrice(optimalHazmatOrder) > calTotalPrice(optimalNonHazmatOrder))
            optimalOrder = optimalHazmatOrder;
        else
            optimalOrder = optimalNonHazmatOrder;

        LoadOptimizerResponse response = getResponse(request, optimalOrder);

        return response;
    }

    public LoadOptimizerResponse getResponse(LoadOptimizerRequest request, List<Order> orders) {
        List<String> orderIds = new ArrayList<>();
        for (Order order: orders)
            orderIds.add(order.getId());

        LoadOptimizerResponse response = LoadOptimizerResponse.builder()
                .truckId(request.getTruck().getId())
        .totalVolumeCuft(calTotalVolume(orders))
                .totalPayoutCents(calTotalPrice(orders))
                .totalWeightLbs(calTotalWeight(orders))
                .selectedOrderIds(orderIds)
                .utilizationWeightPercent(
                (double) calTotalWeight(orders) * 100.0 / request.getTruck().getMaxWeightLbs()
        )
                .utilizationVolumePercent(
                (double) calTotalVolume(orders) * 100.0 / request.getTruck().getMaxVolumeCuft()
        ).build();

        return response;
    }

    private List<Order> getOptimalOrders(List<Order> hazmatOrders) {
        Map<Pair<String, String>, List<Order>> map = new HashMap<>();


        for (Order order: hazmatOrders) {
            String origin = order.getOrigin();
            String destination = order.getDestination();
            Pair<String, String> key = new Pair<>(origin, destination);

            map.putIfAbsent(key, new ArrayList<>());
            map.get(key).add(order);
        }

        List<Order> result = new ArrayList<>();
        long maxPrice = 0;

        for (Map.Entry<Pair<String, String>, List<Order>> entry: map.entrySet()) {
            Pair<String, String> key = entry.getKey();
            List<Order> orders = entry.getValue();

            List<Order> currOptimalOrder = solve(orders);
            long currTotalPrice = calTotalPrice(currOptimalOrder);

            if (currTotalPrice > maxPrice) {
                result = currOptimalOrder;
                maxPrice = currTotalPrice;
            }
        }

        return result;
    }

    public List<Order> solve(List<Order> orders) {
        Collections.sort(orders,
                (a, b) ->
                        a.getDeliveryDate().compareTo(b.getDeliveryDate()));

        int bitMaskResult[] = new int[1];
        long maxPrice[] = new long[1];
        long totalVolume = calTotalVolume(orders);
        long totalWeight = calTotalWeight(orders);

        solve(0, 0, totalVolume, totalWeight, Integer.MAX_VALUE, 0, orders, bitMaskResult, maxPrice);
        int bitMask = bitMaskResult[0];

        List<Order> result = new ArrayList<>();
        for (int i = 0; i <= 22; i++) {
            if (((bitMask >> i) & 1) == 1)
                result.add(orders.get(i));
        }
        return result;
    }

    // Knapsack + Bitmask
    public void solve(int index, int bitMask, long remainingVolume, long remainingWeight, long minDeliveryDay,
                      long totalPrice, List<Order> orders, int result[], long maxPrice[]) {
        int n = orders.size();

        if (index >= n) {
            if (totalPrice > maxPrice[0]) {
                maxPrice[0] = totalPrice;
                result[0] = bitMask;
            }
            return;
        }

        Order currOrder = orders.get(index);
        long currVolume = currOrder.getVolumeCuft();
        long currWeight = currOrder.getWeightLbs();
        long currPickupDay = currOrder.getPickupDate().toEpochDay();
        long currDeliveryDay = currOrder.getDeliveryDate().toEpochDay();
        long currPrice = currOrder.getPayoutCents();

//        Take
        if (currVolume <= remainingVolume
            && currWeight <= remainingWeight
            && currPickupDay <= minDeliveryDay) {
            int currBitMask = bitMask | (1 << index);
            solve(index + 1, currBitMask,
                    remainingVolume - currVolume, remainingWeight - currWeight,
                    Math.min(minDeliveryDay, currDeliveryDay), totalPrice + currPrice,
                    orders, result, maxPrice);
        }

        // Not Take
        solve(index + 1, bitMask, remainingVolume, remainingWeight, minDeliveryDay, totalPrice,
                orders, result, maxPrice);
    }

    public long calTotalWeight(List<Order> orders) {
        long total = 0;
        for (Order order: orders)
            total += order.getWeightLbs();
        return total;
    }

    public long calTotalVolume(List<Order> orders) {
        long total = 0;
        for (Order order: orders)
            total += order.getVolumeCuft();
        return total;
    }

    public long calTotalPrice(List<Order> orders) {
        long total = 0;
        for (Order order: orders)
            total += order.getPayoutCents();
        return total;
    }

    public List<Order> getOrdersByCondition(LoadOptimizerRequest request, boolean isHazmat) {
        List<Order> list = new ArrayList<>();

        for (Order order: request.getOrders()) {
            if (order.isHazmat() == isHazmat)
                list.add(order);
        }
        return list;
    }
}

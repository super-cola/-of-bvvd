package com.bubbletea.service;

import com.bubbletea.dto.AddCupRequest;
import com.bubbletea.dto.CupResponse;
import com.bubbletea.dto.OrderResponse;
import com.bubbletea.exception.BusinessException;
import com.bubbletea.model.Cup;
import com.bubbletea.model.Drink;
import com.bubbletea.model.Order;
import com.bubbletea.model.OrderStatus;
import com.bubbletea.model.Topping;
import com.bubbletea.repository.CupRepository;
import com.bubbletea.repository.CustomerRepository;
import com.bubbletea.repository.DrinkRepository;
import com.bubbletea.repository.OrderRepository;
import com.bubbletea.repository.ToppingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * The order use cases of level 2: create an order, add a cup and read an
 * order. The server computes every price with CupPriceService and never
 * trusts the frontend. Error codes follow the API contract: 404 for an id in
 * the path, 400 for an id in the body.
 */
@Service
public class OrderService {

    private final OrderRepository orders;
    private final CupRepository cups;
    private final CustomerRepository customers;
    private final DrinkRepository drinks;
    private final ToppingRepository toppings;
    private final CupPriceService cupPrice;

    public OrderService(OrderRepository orders, CupRepository cups,
                        CustomerRepository customers, DrinkRepository drinks,
                        ToppingRepository toppings, CupPriceService cupPrice) {
        this.orders = orders;
        this.cups = cups;
        this.customers = customers;
        this.drinks = drinks;
        this.toppings = toppings;
        this.cupPrice = cupPrice;
    }

    /** Creates a new order for a customer. The order starts NEW with no cup. */
    @Transactional
    public OrderResponse createOrder(Long customerId) {
        if (!customers.existsById(customerId)) {
            throw new BusinessException(400, "UNKNOWN_CUSTOMER",
                    "Customer " + customerId + " does not exist");
        }
        Order order = orders.save(new Order(customerId));
        return OrderResponse.of(order, List.of());
    }

    /**
     * Adds a cup to a NEW order: checks the state, loads the drink and the
     * toppings, checks the rules and computes the price on the server.
     */
    @Transactional
    public CupResponse addCup(Long orderId, AddCupRequest request) {
        Order order = orders.findById(orderId)
                .orElseThrow(() -> new BusinessException(404, "UNKNOWN_ORDER",
                        "Order " + orderId + " does not exist"));
        if (order.getStatus() != OrderStatus.NEW) {
            throw new BusinessException(400, "INVALID_STATE",
                    "Order " + orderId + " is " + order.getStatus() + ": it cannot change");
        }

        Drink drink = drinks.findById(request.drinkId())
                .orElseThrow(() -> new BusinessException(400, "UNKNOWN_DRINK",
                        "Drink " + request.drinkId() + " does not exist"));

        List<String> codes = request.toppings() == null ? List.of() : request.toppings();
        cupPrice.checkIce(drink.getKind(), request.ice());
        cupPrice.checkToppings(drink.getKind(), codes);

        List<Topping> cupToppings = loadToppings(codes);
        int priceFen = cupPrice.priceOfCup(drink, request.size(), cupToppings);
        String toppingText = String.join(",", codes);

        Cup cup = cups.save(new Cup(orderId, drink.getId(), request.size(),
                request.ice(), toppingText, priceFen));
        return CupResponse.of(cup, drink.getName());
    }

    /** Reads an order with all its cups, in the order they were added. */
    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long orderId) {
        Order order = orders.findById(orderId)
                .orElseThrow(() -> new BusinessException(404, "UNKNOWN_ORDER",
                        "Order " + orderId + " does not exist"));
        List<Cup> orderCups = cups.findByOrderIdOrderByIdAsc(orderId);
        Map<String, String> drinkNames = drinkNames(orderCups);
        List<CupResponse> cupResponses = orderCups.stream()
                .map(cup -> CupResponse.of(cup, drinkNames.getOrDefault(cup.getDrinkId(), "")))
                .toList();
        return OrderResponse.of(order, cupResponses);
    }

    /** Loads the toppings of the cup and rejects an unknown code with INVALID_DATA. */
    private List<Topping> loadToppings(List<String> codes) {
        if (codes.isEmpty()) {
            return List.of();
        }
        Map<String, Topping> found = toppings.findAllById(codes).stream()
                .collect(Collectors.toMap(Topping::getCode, Function.identity()));
        Set<String> missing = new HashSet<>(codes);
        missing.removeAll(found.keySet());
        if (!missing.isEmpty()) {
            throw new BusinessException(400, "INVALID_DATA",
                    "Unknown topping " + missing.iterator().next());
        }
        // Keep the order of the request, not the order of the query result.
        return codes.stream().map(found::get).toList();
    }

    private Map<String, String> drinkNames(List<Cup> orderCups) {
        List<String> ids = orderCups.stream().map(Cup::getDrinkId).distinct().toList();
        return drinks.findAllById(ids).stream()
                .collect(Collectors.toMap(Drink::getId, Drink::getName));
    }
}

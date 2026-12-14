# Food Delivery Microservices

This project splits the food delivery starter behavior into two independently runnable Spring Boot services. Each service owns its own data; the Orders Service obtains menu prices only through the Restaurant Service's HTTP API.

## Architecture

- **Restaurant Service** owns the menu (`pizza`: 120.0 EGP, `burger`: 90.0 EGP) and serves price lookups.
- **Orders Service** owns order creation and its own in-memory order repository. It calls Restaurant Service with Spring `RestClient`, saves an order only after receiving its price, and never reads Restaurant Service data directly.
- The services are separate Maven modules and run on separate ports. Their in-memory data is local to each service and is not shared.

## Requirements

- Java 17+
- Maven 3.6+

## Run

From the project root, start each service in its own terminal:

```shell
mvn -pl restaurant-service spring-boot:run
```

```shell
mvn -pl orders-service spring-boot:run
```

Restaurant Service listens on port `8081`; Orders Service listens on port `8082`. The Orders Service URL for Restaurant Service defaults to `http://localhost:8081` and can be overridden with the `restaurant.service.url` property.

## Endpoints

### Restaurant Service (`http://localhost:8081`)

```http
GET /menu/price?item=pizza
```

Returns the numeric price (`120.0` for pizza or `90.0` for burger). An unknown item returns HTTP `404 Not Found`.

### Orders Service (`http://localhost:8082`)

```http
POST /orders?customer=Ali&item=pizza
```

Returns `Order for pizza costs 120.0 EGP` for a successful order. If the item is unavailable, the response is HTTP `404` with `Error: not on the menu`. If Restaurant Service cannot be reached or returns a client/server communication error, the response is HTTP `503` with `Error: restaurant service unavailable`.

Example requests:

```shell
curl "http://localhost:8081/menu/price?item=burger"
curl -X POST "http://localhost:8082/orders?customer=Ali&item=pizza"
curl -X POST "http://localhost:8082/orders?customer=Ali&item=sushi"
```

## Test

Run both services' tests from the project root:

```shell
mvn test
```

Or run each service's tests separately:

```shell
mvn -pl restaurant-service test
mvn -pl orders-service test
```

The Orders Service tests check the order behavior and verify that the Restaurant client issues an HTTP `GET /menu/price?item=...` request. The order repository and restaurant menu are separate in-memory stores; data is not persisted across process restarts.

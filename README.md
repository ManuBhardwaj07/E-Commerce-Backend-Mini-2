# Java E-Commerce Backend

A simple Java backend for an e-commerce store using the built-in HTTP server.

## Features

- `GET /products` - list all available products
- `GET /cart` - view current cart items
- `POST /cart/add` - add products to the cart using `productId` and `quantity`
- `POST /order` - place an order from the current cart
- `GET /orders` - list submitted orders

## Build and Run

Open a terminal in this project folder and run:

```sh
javac -d out src/com/ecommerce/backend/*.java src/com/ecommerce/backend/model/*.java src/com/ecommerce/backend/util/*.java
java -cp out com.ecommerce.backend.ECommerceServer
```

Then open `http://localhost:8080` and use the endpoints.

## Example Requests

- List products:
  - `GET http://localhost:8080/products`
- Add to cart:
  - `POST http://localhost:8080/cart/add?productId=1&quantity=2`
- View cart:
  - `GET http://localhost:8080/cart`
- Place order:
  - `POST http://localhost:8080/order`
- List orders:
  - `GET http://localhost:8080/orders`


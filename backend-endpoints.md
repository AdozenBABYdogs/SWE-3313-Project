# Backend API Endpoints

`http://localhost:8080` - local backend url

`X-Session-Token` - header for auth


## Login

`POST /api/auth/login` - Returns the token and the user's role.

## Customers

`POST /api/customers` - add a customer  
`GET /api/customers/{phoneNumber}` - find a customer by phone number  
`PUT /api/customers/{phoneNumber}` - update a customer  
`DELETE /api/customers/{phoneNumber}` - delete a customer (M)  
`GET /api/customers/search?lastName=` - search for a customer by last name

Customer fields:

`firstName`, `lastName`, `phoneNumber`, `address`, `subdivision`, `nearestIntersection`, `cardType`, `deliveryNotes`

## Menu

`GET /api/menu` - get the menu  
`POST /api/menu` - add a menu item (M)  
`PUT /api/menu/{id}` - update a menu item (M)  
`DELETE /api/menu/{id}` - delete a menu item (M)

Menu fields:

`id`, `name`, `category`, `price`

## Orders

`POST /api/orders/calculate` - calculate the total without saving the order  
`POST /api/orders` - create an order  
`GET /api/orders/{id}` - get an order  
`GET /api/orders/customer/{customerId}` - get a customer's orders  
`GET /api/orders` - get all orders  
`GET /api/orders?status=COMPLETED` - filter orders by status  
`PATCH /api/orders/{id}/status?status=READY` - update the order status

Example order:

```json
{
    "phoneNumber": "4045551234",
    "orderType": "PICKUP",
    "readyInMinutes": 30,
    "items": [
        {
            "menuItemId": 1,
            "quantity": 2,
            "size": "MEDIUM",
            "crustType": "THIN",
            "sauceType": "MARINARA",
            "toppings": ["Pepperoni"]
        }
    ]
}
```

Order types: `PICKUP`, `DELIVERY`

Order statuses: `PLACED`, `PREPARING`, `READY`, `COMPLETED`, `CANCELLED`

The different customization options and their extra prices are in `OrderService.java`.

## Payments

`POST /api/payments` - process a payment  
`GET /api/payments/{id}` - get a payment by ID  
`GET /api/payments/order/{orderId}` - get the payment for an order  
`POST /api/payments/order/{orderId}/refund` - refund a payment (M)

Example payment:

```json
{
    "orderId": 1,
    "paymentMethod": "CARD",
    "approved": true
}
```

Payment methods: `CASH`, `CARD`

## Receipts

`GET /api/receipts/{orderId}` - get a receipt as text  
`POST /api/receipts/{orderId}/print` - print a receipt

## Test Login

Employee

Username: `employee`  
Password: `pizza123`

Manager

Username: `manager`  
Password: `manager123`
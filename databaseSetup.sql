CREATE DATABASE pizzaDB;
USE pizzaDB;

CREATE TABLE CUSTOMER (customerID int PRIMARY KEY ,address char(255) ,phoneNumber char(255) ,nearIntersec char(255) ,cardType char(255) ,subDivision char(255) ,lastName char(255) ,firstName char(255) );
CREATE TABLE EMPLOYEE (employeeID int PRIMARY KEY ,employeeUser char(255) ,employeePass char(255) ,isManager boolean);
CREATE TABLE FOODORDER ( orderID int PRIMARY KEY ,items longtext ,totalAmount DECIMAL(10,2), status char(255) ,pickupTime datetime(0) ,orderType char(255) ,fk_customerID int ,CONSTRAINT fk_customerID FOREIGN KEY (fk_customerID) REFERENCES CUSTOMER (customerID));
CREATE TABLE ORDERITEM ( orderItemID int PRIMARY KEY ,crustType char(255) ,itemPrice DECIMAL(10,2) ,toppings char(255) ,quantity int ,sauceType char(255) ,size char(255) ,fk_orderID int ,CONSTRAINT fk_orderID FOREIGN KEY (fk_orderID) REFERENCES FOODORDER (orderID));
CREATE TABLE MENUITEMS (itemID int PRIMARY KEY ,name char(255) ,category char(255) ,price DECIMAL(10,2) ,fk_menuID int ,CONSTRAINT fk_menuID FOREIGN KEY (fk_menuID) REFERENCES FOODORDER (orderID));
CREATE TABLE PAYMENT (paymentId int PRIMARY KEY ,paymentMethod char(255) ,amount DECIMAL(10,2) ,paymentDate DATETIME(0) ,fk_paymentID int ,CONSTRAINT fk_paymentID FOREIGN KEY (fk_paymentID) REFERENCES CUSTOMER (customerID));

CREATE USER 'springuser'@'%' IDENTIFIED BY 'YGL0P'
GRANT ALL PRIVILEGES ON pizzaDB.* TO 'springuser'@'%'
FLUSH PRIVILEGES
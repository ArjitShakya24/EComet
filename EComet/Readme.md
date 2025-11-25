
============================================================
🛒 E-COMET - JAVA GUI CART MANAGEMENT SYSTEM
============================================================

✨ DESCRIPTION
------------------------------------------------------------
E-Comet is a Java Swing-based cart management system that 
includes:
• 🔐 Login & Registration
• 🛍 Product Browsing
• ➕ Add to Cart
• 💳 Checkout System
• 📦 Order Saving (MySQL Database)
• 🔄 Autosave Background Thread
• 🧩 OOP Concepts (Inheritance, Polymorphism, Interfaces)
• 🧵 Multithreading & Synchronization
• 🗂 Collections & Generics
• 🛢 JDBC Connectivity

------------------------------------------------------------
📁 PROJECT STRUCTURE
------------------------------------------------------------
EComet/
  └── src/
      └── ecomet/
          • Main.java
          • LoginGUI.java
          • ECometGUI.java
          • Product.java
          • CartItem.java
          • User.java
          • AppException.java
          • DBConnection.java
          • DAO.java
          • AbstractDAO.java
          • ProductDAO.java
          • OrderDAO.java
          • UserDAO.java
          • Cart.java
          • CartAutoSaver.java
          • Utils.java

  └── lib/
      • mysql-connector-j-8.0.xx.jar

------------------------------------------------------------
🗄 DATABASE SETUP (MYSQL)
------------------------------------------------------------
Run these SQL commands:

CREATE DATABASE ecomet_db;
USE ecomet_db;

CREATE TABLE products (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(150),
  price DECIMAL(10,2),
  stock INT
);

CREATE TABLE users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(100),
  email VARCHAR(150),
  password VARCHAR(255)
);

CREATE TABLE orders (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  total DECIMAL(10,2),
  FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE order_items (
  id INT AUTO_INCREMENT PRIMARY KEY,
  order_id INT,
  product_id INT,
  qty INT,
  price DECIMAL(10,2),
  FOREIGN KEY (order_id) REFERENCES orders(id),
  FOREIGN KEY (product_id) REFERENCES products(id)
);

INSERT INTO users(username,email,password) VALUES ("guest","guest@example.com","guest");

INSERT INTO products (name, price, stock) VALUES
('USB-C Charger', 599, 50),
('Wireless Mouse', 749.5, 40),
('Mechanical Keyboard', 2999, 10),
('Laptop Stand', 1299, 25);

------------------------------------------------------------
⚙ HOW TO RUN (ECLIPSE)
------------------------------------------------------------
1️⃣ Create Java Project → EComet  
2️⃣ Create package "ecomet"  
3️⃣ Add all .java files  
4️⃣ Add MySQL JDBC driver to Classpath  
5️⃣ Update DBConnection.java with your DB credentials  
6️⃣ Run Main.java → Login screen appears  

------------------------------------------------------------
✨ THANK YOU FOR USING E-COMET!
📞 Need improvements? Just ask Chatu 😎
------------------------------------------------------------

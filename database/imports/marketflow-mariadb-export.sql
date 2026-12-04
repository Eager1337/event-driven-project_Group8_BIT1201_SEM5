-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 04, 2026 at 12:20 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `marketflow`
--

-- --------------------------------------------------------

--
-- Table structure for table `products`
--

CREATE TABLE `products` (
  `id` bigint(20) NOT NULL,
  `sku` varchar(40) NOT NULL,
  `name` varchar(120) NOT NULL,
  `category` varchar(60) NOT NULL,
  `price` decimal(12,2) NOT NULL CHECK (`price` >= 0 and `price` <= 9999999.99),
  `stock` int(11) NOT NULL CHECK (`stock` >= 0 and `stock` <= 1000000),
  `reorder_level` int(11) NOT NULL DEFAULT 5 CHECK (`reorder_level` >= 0 and `reorder_level` <= 1000000),
  `active` tinyint(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `products`
--

INSERT INTO `products` (`id`, `sku`, `name`, `category`, `price`, `stock`, `reorder_level`, `active`) VALUES
(1, 'RICE-5KG', 'Local rice 5 kg', 'Food', 185.00, 48, 10, 1),
(2, 'OIL-1L', 'Vegetable oil 1 L', 'Food', 65.00, 34, 8, 1),
(3, 'SUGAR-1KG', 'Sugar 1 kg', 'Food', 32.50, 39, 10, 1),
(4, 'BREAD-001', 'Fresh bread loaf', 'Food', 18.00, 16, 5, 1),
(5, 'WATER-1L', 'Drinking water 1 L', 'Drinks', 12.00, 89, 20, 1),
(6, 'JUICE-500', 'Mango juice 500 ml', 'Drinks', 24.00, 30, 8, 1),
(7, 'SOAP-001', 'Laundry soap', 'Household', 15.50, 8, 10, 1),
(8, 'TISSUE-004', 'Tissue pack', 'Household', 28.00, 21, 5, 1),
(9, 'BOOK-A5', 'A5 exercise book', 'Stationery', 20.00, 49, 10, 1),
(10, 'PEN-BLUE', 'Blue ballpoint pen', 'Stationery', 5.00, 120, 25, 1),
(11, 'TEA-025', 'Tea bags 25 pack', 'Food', 42.00, 4, 6, 1),
(12, 'MILK-400', 'Powdered milk 400 g', 'Food', 88.00, 18, 5, 1);

-- --------------------------------------------------------

--
-- Table structure for table `sales`
--

CREATE TABLE `sales` (
  `id` bigint(20) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `subtotal` decimal(16,2) NOT NULL CHECK (`subtotal` >= 0),
  `discount_percent` int(11) NOT NULL CHECK (`discount_percent` between 0 and 50),
  `total` decimal(12,2) NOT NULL CHECK (`total` >= 0 and `total` <= 9999999.99),
  `payment` varchar(10) NOT NULL CHECK (`payment` in ('CASH','CARD')),
  `tendered` decimal(12,2) NOT NULL,
  `change_due` decimal(12,2) NOT NULL CHECK (`change_due` >= 0)
) ;

--
-- Dumping data for table `sales`
--

INSERT INTO `sales` (`id`, `created_at`, `subtotal`, `discount_percent`, `total`, `payment`, `tendered`, `change_due`) VALUES
(1, '2026-11-24 01:10:31', 72.50, 0, 72.50, 'CASH', 80.00, 7.50),
(2, '2026-11-24 01:12:42', 85.00, 0, 85.00, 'CARD', 85.00, 0.00);

-- --------------------------------------------------------

--
-- Table structure for table `sale_items`
--

CREATE TABLE `sale_items` (
  `id` bigint(20) NOT NULL,
  `sale_id` bigint(20) NOT NULL,
  `product_id` bigint(20) NOT NULL,
  `sku` varchar(40) NOT NULL,
  `product_name` varchar(120) NOT NULL,
  `unit_price` decimal(12,2) NOT NULL CHECK (`unit_price` >= 0),
  `quantity` int(11) NOT NULL CHECK (`quantity` > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `sale_items`
--

INSERT INTO `sale_items` (`id`, `sale_id`, `product_id`, `sku`, `product_name`, `unit_price`, `quantity`) VALUES
(1, 1, 3, 'SUGAR-1KG', 'Sugar 1 kg', 32.50, 1),
(2, 1, 5, 'WATER-1L', 'Drinking water 1 L', 12.00, 1),
(3, 1, 8, 'TISSUE-004', 'Tissue pack', 28.00, 1),
(4, 2, 2, 'OIL-1L', 'Vegetable oil 1 L', 65.00, 1),
(5, 2, 9, 'BOOK-A5', 'A5 exercise book', 20.00, 1);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `products`
--
ALTER TABLE `products`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `sku` (`sku`),
  ADD KEY `ix_products_category_active` (`category`,`active`);

--
-- Indexes for table `sales`
--
ALTER TABLE `sales`
  ADD PRIMARY KEY (`id`),
  ADD KEY `ix_sales_created` (`created_at`);

--
-- Indexes for table `sale_items`
--
ALTER TABLE `sale_items`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_sale_product` (`sale_id`,`product_id`),
  ADD KEY `product_id` (`product_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `products`
--
ALTER TABLE `products`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT for table `sales`
--
ALTER TABLE `sales`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `sale_items`
--
ALTER TABLE `sale_items`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `sale_items`
--
ALTER TABLE `sale_items`
  ADD CONSTRAINT `sale_items_ibfk_1` FOREIGN KEY (`sale_id`) REFERENCES `sales` (`id`),
  ADD CONSTRAINT `sale_items_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;

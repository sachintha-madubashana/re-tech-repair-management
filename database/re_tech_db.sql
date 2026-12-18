-- --------------------------------------------------------
-- Host:                         127.0.0.1
-- Server version:               8.4.5 - MySQL Community Server - GPL
-- Server OS:                    Win64
-- --------------------------------------------------------

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET NAMES utf8 */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;


-- Dumping database structure for re_tech
CREATE DATABASE IF NOT EXISTS `re_tech` /*!40100 DEFAULT CHARACTER SET utf8mb3 */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `re_tech`;

-- Dumping structure for table re_tech.customer
CREATE TABLE IF NOT EXISTS `customer` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `email` varchar(100) DEFAULT NULL,
  `phone` varchar(15) NOT NULL,
  `address` text,
  `created_at` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=55 DEFAULT CHARSET=utf8mb3;

-- Dumping data for table re_tech.customer: ~54 rows (approximately)
INSERT INTO `customer` (`id`, `name`, `email`, `phone`, `address`, `created_at`) VALUES
	(1, 'Kasun Perera', 'kasun.perera@example.com', '0771234567', '12 Galle Road, Colombo 03', '2026-12-05 19:39:51'),
	(2, 'Nimali Silva', 'nimali.silva@example.com', '0712345678', '45 Kandy Road, Kadawatha', '2026-12-05 19:39:53'),
	(3, 'Chathura Fernando', 'chathura.f@example.com', '0763456789', '88 Negombo Road, Wattala', '2026-12-05 19:39:53'),
	(4, 'Dilani Jayawardena', 'dilani.j@example.com', '0754567890', '23 Temple Road, Maharagama', '2026-12-05 19:39:54'),
	(5, 'Ruwan Bandara', 'ruwan.bandara@example.com', '0785678901', '104 Peradeniya Road, Kandy', '2026-12-05 19:39:54'),
	(6, 'Tharindu Wickramasinghe', NULL, '0776789012', '56 Beach Road, Matara', '2026-12-05 19:39:55'),
	(7, 'Sanduni Rajapaksha', 'sanduni.r@example.com', '0717890123', '9 High Level Road, Nugegoda', '2026-12-05 19:39:56'),
	(8, 'Nuwan Dissanayake', 'nuwan.d@example.com', '0768901234', '31 Main Street, Kurunegala', '2026-12-05 19:39:57'),
	(9, 'Hashini Senanayake', 'hashini.s@example.com', '0709012345', '77 Station Road, Gampaha', '2026-12-05 19:39:57'),
	(10, 'Chaminda Karunaratne', 'chaminda.k@example.com', '0770123456', NULL, '2026-12-05 19:39:58'),
	(11, 'Ayesha Kumari', 'ayesha.kumari@example.com', '0711122334', '14 Lake Road, Boralesgamuwa', '2026-12-05 19:39:58'),
	(12, 'Dinesh Gunasekara', 'dinesh.g@example.com', '0762233445', '62 Chilaw Road, Marawila', '2026-12-05 19:39:59'),
	(13, 'Iresha Liyanage', 'iresha.l@example.com', '0753344556', '19 Flower Road, Colombo 07', '2026-12-05 19:40:00'),
	(14, 'Sajith Herath', 'sajith.herath@example.com', '0784455667', '81 Anagarika Dharmapala Mw, Galle', '2026-12-05 19:39:59'),
	(15, 'Madhavi Ranasinghe', NULL, '0775566778', '50 Hospital Road, Kalubowila', '2026-12-05 19:40:01'),
	(16, 'Pradeep Ekanayake', 'pradeep.e@example.com', '0716677889', '27 Jaffna Road, Anuradhapura', '2026-12-05 19:40:03'),
	(17, 'Kavindi Jayasuriya', 'kavindi.j@example.com', '0767788990', '93 Sea Street, Negombo', '2026-12-05 19:40:01'),
	(18, 'Lahiru Rathnayake', 'lahiru.r@example.com', '0708899001', '40 New Town, Ratnapura', '2026-12-05 19:40:04'),
	(19, 'Sachini Abeysekara', 'sachini.a@example.com', '0779900112', '15 Parliament Road, Battaramulla', '2026-12-05 19:40:02'),
	(20, 'Gayan Wijesinghe', 'gayan.w@example.com', '0710011223', '68 Badulla Road, Bandarawela', '2026-12-05 19:40:05'),
	(21, 'Upeksha Samarasinghe', 'upeksha.s@example.com', '0761212121', '33 Park Road, Colombo 05', '2026-12-05 19:40:05'),
	(22, 'Asanka Mendis', 'asanka.mendis@example.com', '0752323232', NULL, '2026-12-05 19:40:06'),
	(23, 'Nilmini Peiris', 'nilmini.peiris@example.com', '0783434343', '71 Moratuwa Road, Piliyandala', '2026-12-05 19:40:06'),
	(24, 'Janaka De Silva', 'janaka.desilva@example.com', '0774545454', '108 Dutugemunu Street, Kohuwala', '2026-12-05 19:40:07'),
	(25, 'Thilini Alwis', 'thilini.alwis@example.com', '0715656565', '29 Hill Street, Dehiwala', '2026-12-05 19:40:08'),
	(26, 'Roshan Cooray', NULL, '0766767676', '84 St. Joseph Street, Wenappuwa', '2026-12-05 19:40:09'),
	(27, 'Nadeesha Rodrigo', 'nadeesha.r@example.com', '0707878787', '52 Ward Place, Colombo 07', '2026-12-05 19:40:08'),
	(28, 'Supun Pathirana', 'supun.p@example.com', '0778989898', '17 Kotte Road, Rajagiriya', '2026-12-05 19:40:10'),
	(29, 'Malsha Gunawardena', 'malsha.g@example.com', '0719090909', '64 Kegalle Road, Polgahawela', '2026-12-05 19:40:11'),
	(30, 'Buddhika Amarasinghe', 'buddhika.a@example.com', '0760101010', '95 Trinco Road, Batticaloa', '2026-12-05 19:40:11'),
	(31, 'Chathurika Fonseka', 'chathurika.f@example.com', '0751357913', '21 Havelock Road, Colombo 05', '2026-12-05 19:40:17'),
	(32, 'Mahesh Nanayakkara', 'mahesh.n@example.com', '0782468024', '39 Matale Road, Dambulla', '2026-12-05 19:40:17'),
	(33, 'Anusha Gamage', 'anusha.gamage@example.com', '0773579135', '76 Puttalam Road, Chilaw', '2026-12-05 19:40:16'),
	(34, 'Isuru Premaratne', 'isuru.p@example.com', '0714680246', NULL, '2026-12-05 19:40:16'),
	(35, 'Shashikala Weerasinghe', 'shashikala.w@example.com', '0765791357', '11 Nawala Road, Narahenpita', '2026-12-05 19:40:15'),
	(36, 'Harsha Kulatunga', 'harsha.k@example.com', '0706802468', '48 Horana Road, Panadura', '2026-12-05 19:40:15'),
	(37, 'Menaka Munasinghe', NULL, '0777913579', '87 Katugastota Road, Kandy', '2026-12-05 19:40:18'),
	(38, 'Duminda Seneviratne', 'duminda.s@example.com', '0718024680', '25 Baseline Road, Colombo 09', '2026-12-05 19:40:14'),
	(39, 'Pavithra Subasinghe', 'pavithra.s@example.com', '0769135791', '59 Avissawella Road, Homagama', '2026-12-05 19:40:20'),
	(40, 'Charith Lokuge', 'charith.lokuge@example.com', '0750246802', '91 Tangalle Road, Hambantota', '2026-12-05 19:40:19'),
	(41, 'Dinusha Vithanage', 'dinusha.v@example.com', '0781472583', '36 Bauddhaloka Mawatha, Colombo 04', '2026-12-05 19:40:20'),
	(42, 'Suresh Jayakody', 'suresh.j@example.com', '0772583694', '73 Kelaniya Road, Peliyagoda', '2026-12-05 19:40:13'),
	(43, 'Hiruni Tennakoon', 'hiruni.t@example.com', '0713694705', '18 Nuwara Eliya Road, Hatton', '2026-12-05 19:40:22'),
	(44, 'Lakmal Kodituwakku', 'lakmal.k@example.com', '0764705816', '42 Wattala Road, Ja-Ela', '2026-12-05 19:40:21'),
	(45, 'Oshadi Balasuriya', 'oshadi.b@example.com', '0705816927', NULL, '2026-12-05 19:40:13'),
	(46, 'Nalin Rajakaruna', 'nalin.r@example.com', '0776927038', '66 Ampara Road, Monaragala', '2026-12-05 19:40:22'),
	(47, 'Rasika Hewage', NULL, '0717038149', '89 Galle Road, Kalutara', '2026-12-05 19:40:23'),
	(48, 'Thushara Gunaratne', 'thushara.g@example.com', '0768149250', '13 Marine Drive, Colombo 06', '2026-12-05 19:40:24'),
	(49, 'Gayani Samarakoon', 'gayani.s@example.com', '0759250361', '54 Gampola Road, Peradeniya', '2026-12-05 19:40:24'),
	(50, 'Chamil Wickramaratne', 'chamil.w@example.com', '0780361472', '98 Negombo Road, Kochchikade', '2026-12-05 19:40:25'),
	(51, 'Amal', 'amal@abc.com', '1234567809', 'asd sadf asdf', '2026-12-05 19:40:25'),
	(52, 'Saman', 'saman@asd.bcd', '0771234678', 'asd sdaf', '2026-12-05 19:40:26'),
	(53, 'Ranmini Perera', NULL, '0789159875', NULL, '2026-12-05 19:40:27'),
	(54, 'Guest', NULL, '0000000000', NULL, '2026-12-05 19:40:27');

-- Dumping structure for table re_tech.device_type
CREATE TABLE IF NOT EXISTS `device_type` (
  `id` int NOT NULL AUTO_INCREMENT,
  `type` varchar(50) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb3;

-- Dumping data for table re_tech.device_type: ~14 rows (approximately)
INSERT INTO `device_type` (`id`, `type`) VALUES
	(1, 'Smartphone'),
	(2, 'Laptop'),
	(3, 'Desktop PC'),
	(4, 'Tablet'),
	(5, 'Smartwatch'),
	(6, 'Gaming Console'),
	(7, 'Monitor'),
	(8, 'Printer'),
	(9, 'All-in-One PC'),
	(10, 'External Hard Drive'),
	(11, 'Networking Router'),
	(12, 'Audio / Headphones'),
	(13, 'Camera'),
	(14, 'Server');

-- Dumping structure for table re_tech.invoice
CREATE TABLE IF NOT EXISTS `invoice` (
  `id` int NOT NULL AUTO_INCREMENT,
  `repair_id` int NOT NULL,
  `processed_by` int NOT NULL,
  `parts_total` decimal(10,2) NOT NULL,
  `service_charge` decimal(10,2) NOT NULL,
  `grand_total` decimal(10,2) NOT NULL,
  `paid_amount` decimal(10,2) NOT NULL,
  `balance` decimal(10,2) NOT NULL,
  `payment_method_id` int NOT NULL,
  `invoice_date` datetime NOT NULL,
  PRIMARY KEY (`id`,`repair_id`),
  KEY `fk_invoice_user1_idx` (`processed_by`),
  KEY `fk_invoice_payment_method1_idx` (`payment_method_id`),
  KEY `fk_invoice_repair1_idx` (`repair_id`),
  CONSTRAINT `fk_invoice_payment_method1` FOREIGN KEY (`payment_method_id`) REFERENCES `payment_method` (`id`),
  CONSTRAINT `fk_invoice_repair1` FOREIGN KEY (`repair_id`) REFERENCES `repair` (`id`),
  CONSTRAINT `fk_invoice_user1` FOREIGN KEY (`processed_by`) REFERENCES `user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb3;

-- Dumping data for table re_tech.invoice: ~19 rows (approximately)
INSERT INTO `invoice` (`id`, `repair_id`, `processed_by`, `parts_total`, `service_charge`, `grand_total`, `paid_amount`, `balance`, `payment_method_id`, `invoice_date`) VALUES
	(1, 1, 1, 28500.00, 4500.00, 33000.00, 35000.00, 2000.00, 1, '2026-11-23 16:40:00'),
	(2, 2, 1, 21000.00, 5500.00, 26500.00, 26500.00, 0.00, 2, '2026-11-27 17:10:00'),
	(4, 3, 1, 11700.00, 3500.00, 15200.00, 20000.00, 4800.00, 1, '2026-12-07 19:26:56'),
	(5, 10, 1, 3200.00, 2500.00, 5700.00, 6000.00, 300.00, 1, '2026-12-08 16:54:04'),
	(8, 14, 1, 9200.00, 3500.00, 12700.00, 13000.00, 300.00, 1, '2026-12-08 17:15:00'),
	(9, 8, 1, 4500.00, 4000.00, 8500.00, 9000.00, 500.00, 1, '2026-12-17 18:08:57'),
	(10, 9, 1, 16500.00, 4500.00, 21000.00, 25000.00, 4000.00, 1, '2026-12-18 17:00:42'),
	(11, 15, 1, 18500.00, 4500.00, 23000.00, 23000.00, 0.00, 2, '2026-12-09 18:05:00'),
	(13, 17, 1, 21500.00, 3500.00, 25000.00, 25000.00, 0.00, 2, '2026-12-11 17:50:00'),
	(15, 23, 1, 3200.00, 2500.00, 5700.00, 6000.00, 300.00, 1, '2026-12-16 18:20:00'),
	(22, 29, 1, 11500.00, 3000.00, 14500.00, 15000.00, 500.00, 1, '2026-12-18 17:50:26');

-- Dumping structure for table re_tech.payment_method
CREATE TABLE IF NOT EXISTS `payment_method` (
  `id` int NOT NULL AUTO_INCREMENT,
  `method` varchar(10) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb3;

-- Dumping data for table re_tech.payment_method: ~2 rows (approximately)
INSERT INTO `payment_method` (`id`, `method`) VALUES
	(1, 'Cash'),
	(2, 'Card');

-- Dumping structure for table re_tech.repair
CREATE TABLE IF NOT EXISTS `repair` (
  `id` int NOT NULL AUTO_INCREMENT,
  `customer_id` int NOT NULL,
  `created_by` int NOT NULL,
  `device_type` int NOT NULL,
  `brand` varchar(50) DEFAULT NULL,
  `model` varchar(50) DEFAULT NULL,
  `serial_number` varchar(50) DEFAULT NULL,
  `reported_fault` text,
  `diagnosis` text,
  `technician_notes` text,
  `technician_id` int NOT NULL,
  `received_date` date DEFAULT NULL,
  `estimated_completion_date` date DEFAULT NULL,
  `estimated_service_charge` decimal(10,2) DEFAULT NULL,
  `final_service_charge` decimal(10,2) DEFAULT NULL,
  `repair_status_id` int NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_repair_customer_idx` (`customer_id`),
  KEY `fk_repair_user1_idx` (`created_by`),
  KEY `fk_repair_device_type1_idx` (`device_type`),
  KEY `fk_repair_technician1_idx` (`technician_id`),
  KEY `fk_repair_repair_status1_idx` (`repair_status_id`),
  CONSTRAINT `fk_repair_customer` FOREIGN KEY (`customer_id`) REFERENCES `customer` (`id`),
  CONSTRAINT `fk_repair_device_type1` FOREIGN KEY (`device_type`) REFERENCES `device_type` (`id`),
  CONSTRAINT `fk_repair_repair_status1` FOREIGN KEY (`repair_status_id`) REFERENCES `repair_status` (`id`),
  CONSTRAINT `fk_repair_technician1` FOREIGN KEY (`technician_id`) REFERENCES `technician` (`id`),
  CONSTRAINT `fk_repair_user1` FOREIGN KEY (`created_by`) REFERENCES `user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb3;

-- Dumping data for table re_tech.repair: ~31 rows (approximately)
INSERT INTO `repair` (`id`, `customer_id`, `created_by`, `device_type`, `brand`, `model`, `serial_number`, `reported_fault`, `diagnosis`, `technician_notes`, `technician_id`, `received_date`, `estimated_completion_date`, `estimated_service_charge`, `final_service_charge`, `repair_status_id`) VALUES
	(1, 1, 1, 1, 'Apple', 'iPhone 13', 'SN-APL-982341', 'Cracked front glass and unresponsive touch on lower half', 'OLED digitizer damaged from drop impact; frame intact', 'Replaced display assembly and tested FaceID & TrueTone', 1, '2026-11-21', '2026-11-23', 4500.00, 4500.00, 5),
	(2, 2, 1, 2, 'Dell', 'Latitude 5420', 'SN-DEL-441092', 'Laptop shuts down under load and several keys not typing', 'Dried thermal paste, clogged cooling fan, and liquid-damaged keyboard', 'Cleaned heatsink, replaced keyboard, upgraded RAM per customer request', 2, '2026-11-24', '2026-11-27', 5000.00, 5500.00, 5),
	(3, 3, 1, 1, 'Samsung', 'Galaxy S22', 'SN-SAM-773120', 'Battery drains rapidly and phone only charges at a specific angle', 'Degraded battery health (64%) and worn USB-C charging port', 'Replaced battery and charging port sub-board; passed fast-charge test', 3, '2026-11-28', '2026-11-30', 3500.00, 3500.00, 5),
	(4, 4, 1, 3, 'Custom Build', 'Ryzen 5 Workstation', 'SN-PC-109483', 'No power when pressing power button', 'Faulty 12V rail on existing power supply unit', 'Replaced PSU with 650W Bronze unit and running final stress tests', 4, '2026-12-01', '2026-12-03', 4000.00, NULL, 3),
	(5, 5, 1, 2, 'HP', 'Pavilion 15', 'SN-HP-559201', 'Loud grinding noise from fan and slow boot times', 'Failing CPU cooling fan bearings and aging SATA drive', 'Inspecting motherboard thermal sensors before quoting replacement parts', 5, '2026-12-04', '2026-12-07', 4000.00, 2500.00, 3),
	(6, 1, 1, 4, 'Apple', 'iPad Air (5th Gen)', 'SN-IPD-330198', 'Device will not turn on after exposure to rain', NULL, 'Logged at front desk; queued for initial hardware inspection', 2, '2026-12-06', '2026-12-09', 3000.00, NULL, 1),
	(7, 3, 1, 6, 'Sony', 'PlayStation 5', 'SN-PS5-884120', 'HDMI port damaged, no video output on TV', 'Lifted solder pads on HDMI port trace', 'Customer declined repair due to motherboard trace damage', 4, '2026-11-18', '2026-11-21', 6500.00, NULL, 6),
	(8, 6, 1, 2, 'HP', 'Pavilion 15-eg2000', 'SN-HP-991204', 'Laptop overheating and shutting down during video calls', 'Seized CPU cooling fan bearing and dried factory thermal compound', 'Installed new cooling fan, applied fresh thermal paste, passed 1-hour thermal stress test', 5, '2026-12-03', '2026-12-06', 4000.00, 4000.00, 5),
	(9, 7, 1, 2, 'Lenovo', 'IdeaPad Slim 3', 'SN-LEN-448910', 'Extremely slow Windows boot and frequent freezing', 'Failing 5400RPM mechanical hard drive with bad sectors', 'Installed 512GB NVMe M.2 SSD, cloned OS and user data, verified boot speed', 2, '2026-12-04', '2026-12-07', 4500.00, 4500.00, 5),
	(10, 8, 1, 1, 'Xiaomi', 'Redmi Note 12 Pro', 'SN-XIA-672315', 'Phone not charging unless cable is pressed upward firmly', 'Bent pins and debris buildup inside USB-C charging sub-board', 'Replaced USB-C charging port flex cable; tested 33W fast charging', 3, '2026-12-05', '2026-12-07', 2500.00, 2500.00, 5),
	(11, 9, 1, 2, 'Asus', 'VivoBook 15', 'SN-ASU-319044', 'Browser tabs crashing and sluggish multitasking performance', 'Insufficient 4GB onboard memory causing heavy disk paging', 'Added Kingston 16GB DDR4 RAM module; ran full MemTest86 pass', 1, '2026-12-05', '2026-12-07', 3000.00, 3000.00, 4),
	(12, 10, 1, 1, 'Apple', 'iPhone 13', 'SN-APL-704512', 'Shattered front screen after accidental drop on concrete', 'Cracked OLED glass and vertical green line across display', 'Replaced OLED display assembly; calibrated TrueTone and tested touch sensitivity', 1, '2026-12-06', '2026-12-07', 4500.00, 4500.00, 4),
	(13, 1, 1, 6, 'XBox', '360', '123456789', 'No Display output', NULL, NULL, 4, '2026-12-14', '2026-12-18', 5000.00, NULL, 1),
	(14, 11, 1, 1, 'Apple', 'iPhone 14', 'SN-APL-551029', 'Battery drops from 40% to 1% in minutes', 'Battery health at 71% with swelling risk', 'Installed new battery and verified cycle count', 1, '2026-12-06', '2026-12-08', 3500.00, 3500.00, 5),
	(15, 12, 1, 2, 'Lenovo', 'IdeaPad Slim 5', 'SN-LEN-883211', 'Flickering horizontal lines on display', 'Damaged eDP display panel', 'Replaced LCD panel; tested brightness and color accuracy', 2, '2026-12-07', '2026-12-09', 4500.00, 4500.00, 5),
	(16, 14, 1, 2, 'Dell', 'Inspiron 15 3520', 'SN-DEL-662019', 'Charger only works at an angle and slow charging', 'Loose DC-in / USB-C power delivery path', 'Replaced 65W adapter and verified charging negotiate', 5, '2026-12-08', '2026-12-10', 3000.00, 3000.00, 4),
	(17, 16, 1, 3, 'Custom Build', 'Ryzen 7 Creator Rig', 'SN-PC-904112', 'Running out of storage during video exports', 'Single 512GB drive nearly full', 'Installed 1TB NVMe SSD and partitioned scratch disk', 4, '2026-12-09', '2026-12-11', 3500.00, 3500.00, 5),
	(18, 17, 1, 2, 'HP', 'Pavilion 15-eh2000', 'SN-HP-774102', 'Cursor jumps randomly and left click fails', 'Swollen battery pressing against trackpad', 'Replaced trackpad assembly and checked internal clearance', 3, '2026-12-10', '2026-12-12', 3500.00, NULL, 3),
	(19, 19, 1, 6, 'Sony', 'PlayStation 5', 'SN-PS5-301944', 'Controller dock port not charging', 'Faulty charging sub-board', 'Awaiting customer approval on quote', 4, '2026-12-11', '2026-12-14', 4000.00, NULL, 2),
	(20, 21, 1, 1, 'Samsung', 'Galaxy S22', 'SN-SAM-118273', 'Overheating while on mobile data', 'Background thermal throttling; battery aging', 'Queued for battery swap and thermal check', 3, '2026-12-12', '2026-12-15', 3500.00, NULL, 1),
	(21, 23, 1, 2, 'Asus', 'ExpertBook B1', 'SN-ASU-550192', 'Blue screens after BIOS update', 'Corrupted NVMe controller firmware/sector', 'Customer requested no paid recovery; returned as-is', 2, '2026-12-12', '2026-12-14', 3000.00, NULL, 6),
	(22, 25, 1, 2, 'Dell', 'Latitude 5430', 'SN-DEL-998120', 'Backlight keys dead on row 2', 'Liquid residue on keyboard ribbon', 'Replaced backlit keyboard and ran key matrix test', 1, '2026-12-13', '2026-12-16', 4500.00, 4500.00, 4),
	(23, 28, 1, 1, 'Xiaomi', 'Redmi Note 12 Pro', 'SN-XIA-440198', 'Intermittent fast charging', 'Worn USB-C flex cable', 'Replaced charging port flex cable; verified 33W charge', 5, '2026-12-14', '2026-12-16', 2500.00, 2500.00, 5),
	(24, 31, 1, 3, 'Custom Build', 'Office Desktop i5', 'SN-PC-331084', 'Random reboots under spreadsheet load', 'Failing PSU under transient load', 'Installed 650W PSU and running burn-in test', 4, '2026-12-15', '2026-12-18', 4000.00, NULL, 3),
	(25, 35, 1, 1, 'Apple', 'iPhone 13', 'SN-APL-220194', 'Green tint after minor drop', NULL, 'Logged at intake; waiting for bench diagnosis', 1, '2026-12-17', '2026-12-20', 4500.00, NULL, 1),
	(26, 36, 1, 1, 'Apple', 'iPhone 13', 'SN-APL-619204', 'Cracked OLED glass and ghost touches', 'Damaged display digitizer assembly', 'Replaced OLED display, calibrated TrueTone, ready for pickup', 1, '2026-12-12', '2026-12-15', 4500.00, 4500.00, 4),
	(27, 38, 1, 2, 'HP', 'Pavilion 15', 'SN-HP-402918', 'Thermal shutdowns during Zoom meetings', 'Failed cooling fan bearing and dried paste', 'Installed new cooling fan, repasted CPU, passed stress test', 5, '2026-12-13', '2026-12-16', 4000.00, 4000.00, 4),
	(28, 40, 1, 1, 'Samsung', 'Galaxy S22', 'SN-SAM-812045', 'Battery drains in under 3 hours', 'Degraded lithium-ion cell (61% health)', 'Replaced battery, verified fast charging, ready for customer', 3, '2026-12-14', '2026-12-16', 3500.00, 3500.00, 4),
	(29, 42, 1, 2, 'Asus', 'VivoBook 15', 'SN-ASU-730194', 'Severe lag with multiple browser tabs', '4GB memory bottleneck', 'Added 16GB DDR4 RAM module, passed MemTest86, ready', 2, '2026-12-14', '2026-12-17', 3000.00, 3000.00, 5),
	(30, 44, 1, 1, 'Apple', 'iPhone 14', 'SN-APL-905112', 'Shuts off outdoors at 25% charge', 'Worn battery pack', 'Replaced battery assembly and confirmed normal discharge', 1, '2026-12-15', '2026-12-17', 3500.00, 3500.00, 4),
	(31, 48, 1, 3, 'Custom Build', 'Editing Tower i7', 'SN-PC-554109', 'Timeline playback stutters on 4K clips', 'Insufficient high-speed scratch storage', 'Installed 1TB NVMe SSD and verified read/write speeds', 4, '2026-12-15', '2026-12-18', 3500.00, 3500.00, 4);

-- Dumping structure for table re_tech.repair_status
CREATE TABLE IF NOT EXISTS `repair_status` (
  `id` int NOT NULL AUTO_INCREMENT,
  `status` varchar(30) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb3;

-- Dumping data for table re_tech.repair_status: ~6 rows (approximately)
INSERT INTO `repair_status` (`id`, `status`) VALUES
	(1, 'Received'),
	(2, 'Diagnosing'),
	(3, 'In Progress'),
	(4, 'Ready for Collection'),
	(5, 'Collected'),
	(6, 'Cancelled');

-- Dumping structure for table re_tech.spare_part
CREATE TABLE IF NOT EXISTS `spare_part` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `category_id` int NOT NULL,
  `compatible_device` varchar(100) NOT NULL,
  `unit_price` decimal(10,2) NOT NULL,
  `stock_quantity` int NOT NULL,
  `reorder_level` int NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_spare_part_spare_part_category1_idx` (`category_id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb3;

-- Dumping data for table re_tech.spare_part: ~14 rows (approximately)
INSERT INTO `spare_part` (`id`, `name`, `category_id`, `compatible_device`, `unit_price`, `stock_quantity`, `reorder_level`) VALUES
	(1, 'iPhone 13 OLED Display Assembly', 1, 'Apple iPhone 13', 28500.00, 14, 3),
	(2, 'Samsung Galaxy S22 Battery', 2, 'Samsung Galaxy S22', 8500.00, 20, 5),
	(3, 'USB-C Charging Port Flex Cable', 3, 'Samsung / Xiaomi', 3200.00, 25, 5),
	(4, 'Kingston 16GB DDR4 Laptop RAM', 5, 'Universal DDR4 Laptops', 11500.00, 15, 4),
	(5, 'Samsung 512GB NVMe M.2 SSD', 6, 'Laptops / Desktops', 16500.00, 10, 20),
	(6, 'Dell Latitude Backlit Keyboard', 7, 'Dell Latitude 5420 / 5430', 9500.00, 8, 2),
	(7, 'HP Pavilion CPU Cooling Fan', 9, 'HP Pavilion 15 Series', 4500.00, 12, 4),
	(8, '650W 80+ Bronze ATX Power Supply', 12, 'Desktop PC', 14000.00, 5, 2),
	(11, 'iPhone 14 Battery Replacement', 2, 'Apple iPhone 14', 9200.00, 16, 4),
	(12, 'WD Blue 1TB NVMe SSD', 6, 'Laptops / Desktops', 21500.00, 9, 3),
	(13, 'Lenovo IdeaPad FHD IPS Panel', 1, 'Lenovo IdeaPad Slim 3 / 5', 18500.00, 7, 2),
	(14, '65W USB-C Laptop Power Adapter', 14, 'Universal USB-C Laptops', 7800.00, 14, 4),
	(15, 'HP Pavilion Trackpad Assembly', 8, 'HP Pavilion 15 Series', 6400.00, 6, 2),
	(16, 'PS5 DualSense Charging Port Board', 3, 'Sony PlayStation 5', 5200.00, 5, 2);

-- Dumping structure for table re_tech.spare_part_allocation
CREATE TABLE IF NOT EXISTS `spare_part_allocation` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `repair_id` int NOT NULL,
  `spare_part_id` int NOT NULL,
  `quantity` int NOT NULL,
  `recorded_unit_price` decimal(10,2) NOT NULL,
  `line_total` decimal(10,2) NOT NULL,
  `allocated_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_spare_part_allocation_repair1_idx` (`repair_id`),
  KEY `fk_spare_part_allocation_spare_part1_idx` (`spare_part_id`),
  CONSTRAINT `fk_spare_part_allocation_repair1` FOREIGN KEY (`repair_id`) REFERENCES `repair` (`id`),
  CONSTRAINT `fk_spare_part_allocation_spare_part1` FOREIGN KEY (`spare_part_id`) REFERENCES `spare_part` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb3;

-- Dumping data for table re_tech.spare_part_allocation: ~27 rows (approximately)
INSERT INTO `spare_part_allocation` (`id`, `repair_id`, `spare_part_id`, `quantity`, `recorded_unit_price`, `line_total`, `allocated_at`) VALUES
	(1, 1, 1, 1, 28500.00, 28500.00, '2026-11-22 10:30:00'),
	(2, 2, 6, 1, 9500.00, 9500.00, '2026-11-25 14:15:00'),
	(3, 2, 4, 1, 11500.00, 11500.00, '2026-11-25 14:20:00'),
	(4, 3, 2, 1, 8500.00, 8500.00, '2026-11-29 11:00:00'),
	(5, 3, 3, 1, 3200.00, 3200.00, '2026-11-29 11:05:00'),
	(6, 4, 8, 2, 14000.00, 28000.00, '2026-12-02 16:00:00'),
	(7, 8, 7, 1, 4500.00, 4500.00, '2026-12-05 10:15:00'),
	(8, 9, 5, 1, 16500.00, 16500.00, '2026-12-06 11:40:00'),
	(9, 10, 3, 1, 3200.00, 3200.00, '2026-12-06 15:20:00'),
	(10, 11, 4, 1, 11500.00, 11500.00, '2026-12-07 09:50:00'),
	(11, 12, 1, 1, 28500.00, 28500.00, '2026-12-07 14:10:00'),
	(12, 13, 7, 2, 4500.00, 9000.00, '2026-12-15 09:34:47'),
	(22, 14, 11, 1, 9200.00, 9200.00, '2026-12-07 11:10:00'),
	(23, 15, 13, 1, 18500.00, 18500.00, '2026-12-08 15:05:00'),
	(24, 16, 14, 1, 7800.00, 7800.00, '2026-12-09 10:20:00'),
	(25, 17, 12, 1, 21500.00, 21500.00, '2026-12-10 13:45:00'),
	(26, 18, 15, 1, 6400.00, 6400.00, '2026-12-11 16:10:00'),
	(27, 19, 16, 1, 5200.00, 5200.00, '2026-12-12 09:30:00'),
	(28, 22, 6, 1, 9500.00, 9500.00, '2026-12-14 14:00:00'),
	(29, 23, 3, 1, 3200.00, 3200.00, '2026-12-15 11:25:00'),
	(30, 24, 8, 1, 14000.00, 14000.00, '2026-12-16 15:50:00'),
	(31, 26, 1, 1, 28500.00, 28500.00, '2026-12-14 10:15:00'),
	(32, 27, 7, 1, 4500.00, 4500.00, '2026-12-15 11:40:00'),
	(33, 28, 2, 1, 8500.00, 8500.00, '2026-12-15 15:20:00'),
	(34, 29, 4, 1, 11500.00, 11500.00, '2026-12-16 09:50:00'),
	(35, 30, 11, 1, 9200.00, 9200.00, '2026-12-16 14:10:00'),
	(36, 31, 12, 1, 21500.00, 21500.00, '2026-12-17 13:05:00');

-- Dumping structure for table re_tech.spare_part_category
CREATE TABLE IF NOT EXISTS `spare_part_category` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb3;

-- Dumping data for table re_tech.spare_part_category: ~15 rows (approximately)
INSERT INTO `spare_part_category` (`id`, `name`) VALUES
	(1, 'Screen / Display'),
	(2, 'Battery'),
	(3, 'Charging Port'),
	(4, 'Motherboard / Logic Board'),
	(5, 'RAM / Memory'),
	(6, 'Storage (SSD / HDD)'),
	(7, 'Keyboard'),
	(8, 'Trackpad / Touchpad'),
	(9, 'Cooling Fan / Heatsink'),
	(10, 'Camera Module'),
	(11, 'Speaker / Audio'),
	(12, 'Power Supply Unit (PSU)'),
	(13, 'Casing / Housing'),
	(14, 'Cables & Connectors'),
	(15, 'Buttons & Switches');

-- Dumping structure for table re_tech.technician
CREATE TABLE IF NOT EXISTS `technician` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb3;

-- Dumping data for table re_tech.technician: ~5 rows (approximately)
INSERT INTO `technician` (`id`, `name`) VALUES
	(1, 'Kasun Perera'),
	(2, 'Nimal Silva'),
	(3, 'Dilshan Fernando'),
	(4, 'Tharindu Jayawardena'),
	(5, 'Chathura Bandara');

-- Dumping structure for table re_tech.user
CREATE TABLE IF NOT EXISTS `user` (
  `id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL,
  `password` varchar(100) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb3;

-- Dumping data for table re_tech.user: ~1 rows (approximately)
INSERT INTO `user` (`id`, `username`, `password`) VALUES
	(1, 'admin', '$2a$12$9.g7Y2zY0leOKA3puWtiDOzyDkjsUf8tXhr3A0GmxRlZ7CFFRdfJm');

/*!40103 SET TIME_ZONE=IFNULL(@OLD_TIME_ZONE, 'system') */;
/*!40101 SET SQL_MODE=IFNULL(@OLD_SQL_MODE, '') */;
/*!40014 SET FOREIGN_KEY_CHECKS=IFNULL(@OLD_FOREIGN_KEY_CHECKS, 1) */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40111 SET SQL_NOTES=IFNULL(@OLD_SQL_NOTES, 1) */;

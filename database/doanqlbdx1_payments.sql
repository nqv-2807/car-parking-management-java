-- MySQL dump 10.13  Distrib 8.0.40, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: doanqlbdx1
-- ------------------------------------------------------
-- Server version	8.0.40

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `payments`
--

DROP TABLE IF EXISTS `payments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payments` (
  `payment_id` int NOT NULL AUTO_INCREMENT,
  `ticket_ref` int NOT NULL,
  `exit_time` datetime NOT NULL,
  `amount_paid` decimal(10,2) DEFAULT NULL,
  `payment_method` enum('Tiền mặt','Chuyển khoản','Thành viên') NOT NULL,
  PRIMARY KEY (`payment_id`),
  KEY `ticket_ref` (`ticket_ref`),
  CONSTRAINT `payments_ibfk_1` FOREIGN KEY (`ticket_ref`) REFERENCES `tickets` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=106 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `payments`
--

LOCK TABLES `payments` WRITE;
/*!40000 ALTER TABLE `payments` DISABLE KEYS */;
INSERT INTO `payments` VALUES (56,1,'2025-05-21 12:15:00',0.00,'Thành viên'),(57,2,'2025-05-22 03:30:00',0.00,'Thành viên'),(58,3,'2025-05-22 22:45:00',0.00,'Thành viên'),(59,4,'2025-05-23 06:00:00',0.00,'Thành viên'),(60,5,'2025-05-23 19:15:00',0.00,'Thành viên'),(61,6,'2025-05-24 02:30:00',0.00,'Thành viên'),(62,7,'2025-05-24 15:45:00',0.00,'Thành viên'),(63,8,'2025-05-25 05:00:00',0.00,'Thành viên'),(64,9,'2025-05-23 20:15:00',0.00,'Thành viên'),(65,10,'2025-05-24 09:30:00',0.00,'Thành viên'),(66,11,'2025-05-24 22:45:00',0.00,'Thành viên'),(67,12,'2025-05-25 12:00:00',0.00,'Thành viên'),(68,13,'2025-05-25 13:15:00',0.00,'Thành viên'),(69,14,'2025-05-24 02:30:00',0.00,'Thành viên'),(70,15,'2025-05-24 03:45:00',0.00,'Thành viên'),(71,16,'2025-05-24 17:00:00',0.00,'Thành viên'),(72,17,'2025-05-24 08:15:00',0.00,'Thành viên'),(73,18,'2025-05-24 21:30:00',0.00,'Thành viên'),(74,19,'2025-05-25 10:45:00',0.00,'Thành viên'),(75,20,'2025-05-26 12:00:00',0.00,'Thành viên'),(76,21,'2025-05-27 13:15:00',0.00,'Thành viên'),(77,22,'2025-05-25 14:30:00',45000.00,'Tiền mặt'),(78,23,'2025-05-25 03:45:00',45000.00,'Chuyển khoản'),(79,24,'2025-05-25 17:00:00',45000.00,'Tiền mặt'),(80,25,'2025-05-25 08:15:00',30000.00,'Chuyển khoản'),(81,26,'2025-05-25 21:30:00',45000.00,'Tiền mặt'),(82,27,'2025-05-26 10:45:00',45000.00,'Chuyển khoản'),(83,28,'2025-05-26 12:00:00',45000.00,'Tiền mặt'),(84,29,'2025-05-26 13:15:00',45000.00,'Chuyển khoản'),(85,30,'2025-05-26 14:30:00',45000.00,'Tiền mặt'),(86,31,'2025-05-26 15:45:00',45000.00,'Chuyển khoản'),(87,32,'2025-05-26 17:00:00',45000.00,'Tiền mặt'),(88,33,'2025-05-26 08:15:00',30000.00,'Chuyển khoản'),(89,34,'2025-05-26 21:30:00',45000.00,'Tiền mặt'),(90,35,'2025-05-27 10:45:00',45000.00,'Chuyển khoản'),(91,36,'2025-05-27 12:00:00',45000.00,'Tiền mặt'),(92,37,'2025-05-27 13:15:00',45000.00,'Chuyển khoản'),(93,38,'2025-05-27 14:30:00',45000.00,'Tiền mặt'),(94,39,'2025-05-27 15:45:00',45000.00,'Chuyển khoản'),(95,40,'2025-05-27 17:00:00',45000.00,'Tiền mặt'),(96,41,'2025-05-27 08:15:00',30000.00,'Chuyển khoản'),(97,42,'2025-05-27 21:30:00',45000.00,'Tiền mặt'),(98,43,'2025-05-28 10:45:00',45000.00,'Chuyển khoản'),(99,44,'2025-05-28 12:00:00',45000.00,'Tiền mặt'),(100,45,'2025-05-28 13:15:00',45000.00,'Chuyển khoản'),(101,46,'2025-05-28 14:30:00',45000.00,'Tiền mặt'),(102,47,'2025-05-28 15:45:00',45000.00,'Chuyển khoản'),(103,48,'2025-05-28 17:00:00',45000.00,'Tiền mặt'),(104,49,'2025-05-28 08:15:00',30000.00,'Chuyển khoản'),(105,50,'2025-05-28 21:30:00',45000.00,'Tiền mặt');
/*!40000 ALTER TABLE `payments` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-05-28  9:34:23

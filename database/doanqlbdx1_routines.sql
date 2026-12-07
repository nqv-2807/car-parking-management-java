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
-- Temporary view structure for view `invoice_view`
--

DROP TABLE IF EXISTS `invoice_view`;
/*!50001 DROP VIEW IF EXISTS `invoice_view`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `invoice_view` AS SELECT 
 1 AS `ticket_code`,
 1 AS `license_plate`,
 1 AS `entry_time`,
 1 AS `exit_time`,
 1 AS `amount_paid`,
 1 AS `payment_method`*/;
SET character_set_client = @saved_cs_client;

--
-- Temporary view structure for view `vehicle_view`
--

DROP TABLE IF EXISTS `vehicle_view`;
/*!50001 DROP VIEW IF EXISTS `vehicle_view`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `vehicle_view` AS SELECT 
 1 AS `ticket_code`,
 1 AS `owner_name`,
 1 AS `phone_number`,
 1 AS `license_plate`,
 1 AS `entry_time`,
 1 AS `ticket_type`,
 1 AS `membership_status`*/;
SET character_set_client = @saved_cs_client;

--
-- Final view structure for view `invoice_view`
--

/*!50001 DROP VIEW IF EXISTS `invoice_view`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `invoice_view` AS select `t`.`ticket_id` AS `ticket_code`,`t`.`license_plate` AS `license_plate`,`t`.`entry_time` AS `entry_time`,`p`.`exit_time` AS `exit_time`,`p`.`amount_paid` AS `amount_paid`,`p`.`payment_method` AS `payment_method` from (`payments` `p` join `tickets` `t` on((`p`.`ticket_ref` = `t`.`id`))) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `vehicle_view`
--

/*!50001 DROP VIEW IF EXISTS `vehicle_view`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `vehicle_view` AS select `t`.`ticket_id` AS `ticket_code`,`m`.`full_name` AS `owner_name`,`m`.`phone_number` AS `phone_number`,`v`.`license_plate` AS `license_plate`,`v`.`entry_time` AS `entry_time`,`v`.`ticket_type` AS `ticket_type`,(case when (`m`.`expire_date` is null) then 'Khách vãng lai' when (`m`.`expire_date` >= curdate()) then 'Còn hạn' else 'Hết hạn' end) AS `membership_status` from ((`vehicles` `v` join `tickets` `t` on(((`v`.`license_plate` = `t`.`license_plate`) and (`v`.`entry_time` = `t`.`entry_time`)))) left join `members` `m` on((`v`.`member_id` = `m`.`member_id`))) where (`t`.`is_valid` = true) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-05-28  9:34:23

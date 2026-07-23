/*M!999999\- enable the sandbox mode */ 
-- MariaDB dump 10.19-11.8.8-MariaDB, for Linux (x86_64)
--
-- Host: localhost    Database: joblink_db
-- ------------------------------------------------------
-- Server version	11.8.8-MariaDB

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*M!100616 SET @OLD_NOTE_VERBOSITY=@@NOTE_VERBOSITY, NOTE_VERBOSITY=0 */;

--
-- Table structure for table `applications`
--

DROP TABLE IF EXISTS `applications`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `applications` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `job_id` int(11) NOT NULL,
  `candidate_id` int(11) NOT NULL,
  `cv_url` varchar(255) DEFAULT NULL,
  `cover_letter` tinytext DEFAULT NULL,
  `status` enum('pending','reviewing','interview','accepted','rejected') NOT NULL DEFAULT 'pending',
  `applied_at` timestamp NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `unique_application` (`job_id`,`candidate_id`),
  KEY `candidate_id` (`candidate_id`),
  CONSTRAINT `applications_ibfk_1` FOREIGN KEY (`job_id`) REFERENCES `jobs` (`id`) ON DELETE CASCADE,
  CONSTRAINT `applications_ibfk_2` FOREIGN KEY (`candidate_id`) REFERENCES `candidates` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=27 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `applications`
--

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `applications` WRITE;
/*!40000 ALTER TABLE `applications` DISABLE KEYS */;
INSERT INTO `applications` VALUES
(21,6,1,'candidateCv/JobNo6/.uid1.canid1.image/png.2026-07-11T04:32:50.677441472Z','Hehe djt me may','interview','2026-07-11 04:32:51','2026-07-11 04:32:51'),
(23,5,1,'candidateCv/JobNo5/profile.uid1.canid1','Hehe djt me may','accepted','2026-07-13 02:33:22','2026-07-13 02:33:41'),
(24,7,1,'candidateCv/JobNo7/profile.uid1.canid1','Hehe djt me may','accepted','2026-07-13 02:33:25','2026-07-13 02:33:41'),
(25,9,1,'candidateCv/JobNo9/profile.uid1.canid1','Hehe djt me may','rejected','2026-07-13 02:33:27','2026-07-13 02:33:41'),
(26,3,1,'candidateCv/JobNo3/profile.uid1.canid1','Hehe djt me may','interview','2026-07-13 05:35:51','2026-07-13 05:35:51');
/*!40000 ALTER TABLE `applications` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

--
-- Table structure for table `candidates`
--

DROP TABLE IF EXISTS `candidates`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `candidates` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL,
  `full_name` varchar(150) NOT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `address` varchar(255) DEFAULT NULL,
  `birth_date` date DEFAULT NULL,
  `gender` enum('male','female','other') DEFAULT NULL,
  `skills` tinytext DEFAULT NULL,
  `experience` tinytext DEFAULT NULL,
  `education` tinytext DEFAULT NULL,
  `cv_url` varchar(255) DEFAULT NULL,
  `avatar_url` varchar(255) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT current_timestamp(),
  `is_searchable` tinyint(1) NOT NULL DEFAULT 1,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `candidates_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `candidates`
--

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `candidates` WRITE;
/*!40000 ALTER TABLE `candidates` DISABLE KEYS */;
INSERT INTO `candidates` VALUES
(1,1,'Tong xuan nghia','0909876543','Tren troi asdfasdfasdfasdf dat','1999-05-15','female','JavaScript, Node.js, React, MySQL','1 nam kinh nghiem','Dit me met vai lon','candidateCv/profile.uid1.canid1','candidateAvt/avatar.uid1.canid1',NULL,0),
(3,5,'Hehehaha',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,0);
/*!40000 ALTER TABLE `candidates` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

--
-- Table structure for table `categories`
--

DROP TABLE IF EXISTS `categories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `categories` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `slug` varchar(100) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `name` (`name`),
  UNIQUE KEY `slug` (`slug`),
  UNIQUE KEY `UKt8o6pivur7nn124jehx7cygw5` (`name`),
  UNIQUE KEY `UKoul14ho7bctbefv8jywp5v3i2` (`slug`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categories`
--

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `categories` WRITE;
/*!40000 ALTER TABLE `categories` DISABLE KEYS */;
INSERT INTO `categories` VALUES
(1,'Cong nghe thong tin','cong-nghe-thong-tin'),
(2,'Kinh doanh / Ban hang','kinh-doanh-ban-hang'),
(3,'Marketing / Truyen thong','marketing-truyen-thong'),
(4,'Ke toan / Kiem toan','ke-toan-kiem-toan'),
(5,'Nhan su / Hanh chinh','nhan-su-hanh-chinh'),
(6,'Thiet ke / Sang tao','thiet-ke-sang-tao'),
(7,'Cham soc khach hang','cham-soc-khach-hang'),
(8,'Logistics / Van tai','logistics-van-tai');
/*!40000 ALTER TABLE `categories` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

--
-- Table structure for table `companies`
--

DROP TABLE IF EXISTS `companies`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `companies` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL,
  `company_name` varchar(200) NOT NULL,
  `tax_code` varchar(50) DEFAULT NULL,
  `description` tinytext DEFAULT NULL,
  `logo_url` varchar(255) DEFAULT NULL,
  `website` varchar(255) DEFAULT NULL,
  `address` varchar(255) DEFAULT NULL,
  `scale` varchar(50) DEFAULT NULL,
  `status` enum('pending','approved','rejected') NOT NULL DEFAULT 'pending',
  `created_at` timestamp NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `companies_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `companies`
--

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `companies` WRITE;
/*!40000 ALTER TABLE `companies` DISABLE KEYS */;
INSERT INTO `companies` VALUES
(1,2,'test ssss',NULL,'hehe',NULL,NULL,'dfsfsfsfsf',NULL,'approved',NULL),
(2,3,'XuanNghia',NULL,NULL,NULL,NULL,NULL,NULL,'pending',NULL),
(3,6,'XuanNghia',NULL,NULL,NULL,NULL,NULL,NULL,'pending',NULL);
/*!40000 ALTER TABLE `companies` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

--
-- Table structure for table `company_subscriptions`
--

DROP TABLE IF EXISTS `company_subscriptions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `company_subscriptions` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `company_id` int(11) NOT NULL,
  `package_id` int(11) NOT NULL,
  `payment_id` int(11) DEFAULT NULL,
  `started_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `expires_at` timestamp NOT NULL,
  `job_posts_used` int(11) NOT NULL DEFAULT 0,
  `vip_posts_used` int(11) NOT NULL DEFAULT 0,
  `cv_views_used` int(11) NOT NULL DEFAULT 0,
  `status` tinytext NOT NULL DEFAULT 'active',
  PRIMARY KEY (`id`),
  KEY `company_id` (`company_id`),
  KEY `package_id` (`package_id`),
  KEY `payment_id` (`payment_id`),
  CONSTRAINT `company_subscriptions_ibfk_1` FOREIGN KEY (`company_id`) REFERENCES `companies` (`id`) ON DELETE CASCADE,
  CONSTRAINT `company_subscriptions_ibfk_2` FOREIGN KEY (`package_id`) REFERENCES `packages` (`id`),
  CONSTRAINT `company_subscriptions_ibfk_3` FOREIGN KEY (`payment_id`) REFERENCES `payments` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `company_subscriptions`
--

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `company_subscriptions` WRITE;
/*!40000 ALTER TABLE `company_subscriptions` DISABLE KEYS */;
INSERT INTO `company_subscriptions` VALUES
(1,1,3,6,'2026-07-11 21:13:11','2026-08-10 21:13:11',0,0,0,'active'),
(2,1,2,7,'2026-07-11 21:13:17','2026-08-10 21:13:17',0,0,0,'active');
/*!40000 ALTER TABLE `company_subscriptions` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

--
-- Table structure for table `jobs`
--

DROP TABLE IF EXISTS `jobs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `jobs` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `company_id` int(11) NOT NULL,
  `category_id` int(11) DEFAULT NULL,
  `title` varchar(200) NOT NULL,
  `description` tinytext NOT NULL,
  `requirements` tinytext DEFAULT NULL,
  `benefits` tinytext DEFAULT NULL,
  `salary_min` decimal(38,2) DEFAULT NULL,
  `salary_max` decimal(38,2) DEFAULT NULL,
  `salary_negotiable` tinyint(1) NOT NULL DEFAULT 0,
  `location` varchar(255) DEFAULT NULL,
  `job_type` enum('full_time','part_time','internship','remote') NOT NULL DEFAULT 'full_time',
  `experience_level` varchar(100) DEFAULT NULL,
  `vacancies` int(11) NOT NULL DEFAULT 1,
  `deadline` date DEFAULT NULL,
  `status` enum('active','closed','expired') NOT NULL DEFAULT 'active',
  `views` int(11) NOT NULL DEFAULT 0,
  `created_at` timestamp NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `is_vip` tinyint(1) NOT NULL DEFAULT 0,
  `is_featured` tinyint(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `company_id` (`company_id`),
  KEY `category_id` (`category_id`),
  FULLTEXT KEY `ft_title_desc` (`title`,`description`),
  CONSTRAINT `jobs_ibfk_1` FOREIGN KEY (`company_id`) REFERENCES `companies` (`id`) ON DELETE CASCADE,
  CONSTRAINT `jobs_ibfk_2` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `jobs`
--

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `jobs` WRITE;
/*!40000 ALTER TABLE `jobs` DISABLE KEYS */;
INSERT INTO `jobs` VALUES
(3,1,NULL,'Lap trinh vien Backend Node.js','Phat trien va bao tri he thong API...','Thanh thao JavaScript/Node.js...','Luong thang 13...',NULL,NULL,0,'Cau Giay, Ha Noi','full_time',NULL,0,NULL,'active',1,NULL,NULL,0,0),
(5,1,1,'Lap trinh vien Backend Node.js','Phat trien va bao tri he thong API...','Thanh thao JavaScript/Node.js...','Luong thang 13...',12000000.00,20000000.00,0,'Cau Giay, Ha Noi','full_time','1-2 nam',0,NULL,'active',0,NULL,NULL,0,0),
(6,1,1,'Lap trinh vien Backend Node.js','Phat trien va bao tri he thong API...','Thanh thao JavaScript/Node.js...','Luong thang 13...',12000000.00,20000000.00,0,'Cau Giay, Ha Noi','full_time','1-2 nam',3,NULL,'active',6,NULL,NULL,0,0),
(7,1,1,'Lap trinh vien Backend Node.js','Phat trien va bao tri he thong API...','Thanh thao JavaScript/Node.js...','Luong thang 13...',12000000.00,20000000.00,0,'Cau Giay, Ha Noi','full_time','1-2 nam',3,NULL,'active',2,'2026-07-09 03:35:50','2026-07-09 03:35:50',0,0),
(8,1,1,'Lap trinh vien Backend Node.js','Phat trien va bao tri he thong API...','Thanh thao JavaScript/Node.js...','Luong thang 13...',12000000.00,20000000.00,0,'Cau Giay, Ha Noi','full_time','1-2 nam',3,NULL,'active',0,'2026-07-09 03:36:39','2026-07-09 03:36:39',1,1),
(9,1,1,'Lap trinh vien Backend Node.js','Phat trien va bao tri he thong API...','Thanh thao JavaScript/Node.js...','Luong thang 13...',12000000.00,20000000.00,0,'Cau Giay, Ha Noi','full_time','1-2 nam',3,NULL,'active',3,'2026-07-09 03:42:02','2026-07-09 03:42:02',1,1);
/*!40000 ALTER TABLE `jobs` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

--
-- Table structure for table `packages`
--

DROP TABLE IF EXISTS `packages`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `packages` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `code` varchar(50) NOT NULL,
  `price` decimal(38,2) NOT NULL DEFAULT 0.00,
  `duration_days` int(11) NOT NULL DEFAULT 30,
  `max_job_posts` int(11) NOT NULL DEFAULT 3,
  `max_vip_posts` int(11) NOT NULL DEFAULT 0,
  `can_search_cv` tinyint(1) NOT NULL DEFAULT 0,
  `max_cv_views` int(11) NOT NULL DEFAULT 0,
  `description` tinytext DEFAULT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT 1,
  `sort_order` int(11) NOT NULL DEFAULT 0,
  `created_at` timestamp NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `code` (`code`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `packages`
--

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `packages` WRITE;
/*!40000 ALTER TABLE `packages` DISABLE KEYS */;
INSERT INTO `packages` VALUES
(1,'Mien phi','free',0.00,30,3,0,0,0,'Dang toi da 3 tin/thang, khong co tin VIP.',1,0,'2026-07-06 03:06:52'),
(2,'Basic','basic',1500000.00,30,10,2,0,0,'10 tin/thang, 2 tin VIP noi bat.',1,1,'2026-07-06 03:06:52'),
(3,'Pro','pro',3500000.00,30,30,10,1,50,'30 tin/thang, 10 tin VIP, tim kiem 50 CV ung vien.',1,2,'2026-07-06 03:06:52'),
(4,'Enterprise','enterprise',8000000.00,30,999,999,1,999,'Khong gioi han tin dang, tin VIP va xem CV ung vien.',1,3,'2026-07-06 03:06:52');
/*!40000 ALTER TABLE `packages` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

--
-- Table structure for table `payments`
--

DROP TABLE IF EXISTS `payments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `payments` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `company_id` int(11) NOT NULL,
  `package_id` int(11) NOT NULL,
  `amount` decimal(38,2) NOT NULL,
  `status` tinytext NOT NULL DEFAULT 'pending',
  `payment_method` tinytext NOT NULL DEFAULT 'demo',
  `transaction_code` varchar(100) DEFAULT NULL,
  `note` tinytext DEFAULT NULL,
  `paid_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `company_id` (`company_id`),
  KEY `package_id` (`package_id`),
  CONSTRAINT `payments_ibfk_1` FOREIGN KEY (`company_id`) REFERENCES `companies` (`id`) ON DELETE CASCADE,
  CONSTRAINT `payments_ibfk_2` FOREIGN KEY (`package_id`) REFERENCES `packages` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `payments`
--

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `payments` WRITE;
/*!40000 ALTER TABLE `payments` DISABLE KEYS */;
INSERT INTO `payments` VALUES
(1,1,1,0.00,'pending','momo','JL17838290225215855',NULL,NULL,'2026-07-11 21:03:42'),
(2,1,1,0.00,'pending','momo','JL17838291493775262',NULL,NULL,'2026-07-11 21:05:49'),
(3,1,1,0.00,'pending','momo','JL17838292965185503',NULL,NULL,'2026-07-11 21:08:16'),
(4,1,2,1500000.00,'pending','momo','JL17838293212701710',NULL,NULL,'2026-07-11 21:08:41'),
(5,1,3,3500000.00,'pending','momo','JL17838294830118184',NULL,NULL,'2026-07-11 21:11:23'),
(6,1,3,3500000.00,'completed','demo','JL17838295916866970',NULL,'2026-07-11 21:13:11','2026-07-11 21:13:11'),
(7,1,2,1500000.00,'completed','demo','JL17838295972971687',NULL,'2026-07-11 21:13:17','2026-07-11 21:13:17'),
(8,1,2,1500000.00,'pending','bank_transfer','JL17838296869711570',NULL,NULL,'2026-07-11 21:14:46');
/*!40000 ALTER TABLE `payments` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

--
-- Table structure for table `saved_jobs`
--

DROP TABLE IF EXISTS `saved_jobs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `saved_jobs` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `candidate_id` int(11) NOT NULL,
  `job_id` int(11) NOT NULL,
  `saved_at` timestamp NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `unique_save` (`candidate_id`,`job_id`),
  UNIQUE KEY `UK6e7b2qng7km656gwv8c4cv8kj` (`candidate_id`,`job_id`),
  KEY `job_id` (`job_id`),
  CONSTRAINT `saved_jobs_ibfk_1` FOREIGN KEY (`candidate_id`) REFERENCES `candidates` (`id`) ON DELETE CASCADE,
  CONSTRAINT `saved_jobs_ibfk_2` FOREIGN KEY (`job_id`) REFERENCES `jobs` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `saved_jobs`
--

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `saved_jobs` WRITE;
/*!40000 ALTER TABLE `saved_jobs` DISABLE KEYS */;
INSERT INTO `saved_jobs` VALUES
(2,1,9,'2026-07-09 04:21:04'),
(3,1,8,'2026-07-09 04:21:48'),
(5,1,5,'2026-07-09 04:22:27'),
(7,1,7,'2026-07-13 05:18:32');
/*!40000 ALTER TABLE `saved_jobs` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `email` varchar(150) NOT NULL,
  `password` varchar(255) DEFAULT NULL,
  `role` enum('admin','company','candidate') NOT NULL,
  `status` enum('active','pending','banned') NOT NULL DEFAULT 'active',
  `created_at` timestamp NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `oauth_provider` varchar(20) DEFAULT NULL COMMENT 'google | github | facebook',
  `oauth_id` varchar(100) DEFAULT NULL,
  `display_name` varchar(150) DEFAULT NULL,
  `social_avatar` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `email` (`email`),
  UNIQUE KEY `UK6dotkott2kjsp8vw4d0m25fb7` (`email`),
  UNIQUE KEY `uq_oauth` (`oauth_provider`,`oauth_id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES
(1,'test1@gmail.com','$2a$10$OgjIQ.I4EFOBEJRkroxzGuA/h5B4hynyd.PcpQ9EsXwG9x8zFZLHm','candidate','active',NULL,NULL,NULL,NULL,NULL,NULL),
(2,'xuannghia2004@gmail.com','$2a$10$jBeFZLYBHfgHNKVnczoyKuMQN2kubcRKGT1n4c8LmK4eVXhc7drVC','company','active',NULL,'2026-07-11 01:51:50',NULL,NULL,NULL,NULL),
(3,'xuannghia20041@gmail.com','$2a$10$SqGrSjIhUCLNxpC6tPzKWu1At7i0Bpgu862WnYhHKGz4yt6Jy83eq','company','pending',NULL,'2026-07-10 15:03:13',NULL,NULL,NULL,NULL),
(4,'admin@gmail.com','$2a$10$NgoLANAcTUTTu2VK4SIgt.vrvfMGjC2VAe0/thAXDcRZVybz4blPq','admin','active','2026-07-10 13:24:25','2026-07-10 15:02:54',NULL,NULL,NULL,NULL),
(5,'aassdd1@gmail.com','$2a$10$Sm9uWo/bu7loI8LP0/tG2OHVHF/Ybv7oUjWvee1gpWapJBpUpJqsG','candidate','active','2026-07-13 05:11:07','2026-07-13 05:11:07',NULL,NULL,NULL,NULL),
(6,'xuannghia200412@gmail.com','$2a$10$0gVx/28DX8TBWKIGBVACQudw9ugUvUZ/Nk5oQO7A.2jNa0nQAhAeG','company','pending','2026-07-13 05:11:42','2026-07-13 05:11:42',NULL,NULL,NULL,NULL);
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

--
-- Dumping routines for database 'joblink_db'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*M!100616 SET NOTE_VERBOSITY=@OLD_NOTE_VERBOSITY */;

-- Dump completed on 2026-07-13 22:14:29

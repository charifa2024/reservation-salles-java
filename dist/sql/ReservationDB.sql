-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Hôte : localhost
-- Généré le : ven. 27 nov. 2026 à 12:30
-- Version du serveur : 10.4.28-MariaDB
-- Version de PHP : 8.2.4

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de données : `ReservationDB`
--

-- --------------------------------------------------------

--
-- Structure de la table `reservation`
--

CREATE TABLE `reservation` (
  `id` int(11) NOT NULL,
  `idUtilisateur` int(11) NOT NULL,
  `idSalle` int(11) NOT NULL,
  `date` date NOT NULL,
  `heureDebut` time NOT NULL,
  `heureFin` time NOT NULL,
  `motif` varchar(255) DEFAULT NULL,
  `statut` enum('CONFIRMEE','ANNULEE') NOT NULL DEFAULT 'CONFIRMEE'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `reservation`
--

INSERT INTO `reservation` (`id`, `idUtilisateur`, `idSalle`, `date`, `heureDebut`, `heureFin`, `motif`, `statut`) VALUES
(2, 1, 2, '2026-11-29', '09:00:00', '10:30:00', 'Test réseau', 'CONFIRMEE'),
(5, 3, 1, '2026-11-28', '09:00:00', '10:00:00', 'testing reservation', 'CONFIRMEE');

--
-- Déclencheurs `reservation`
--
DELIMITER $$
CREATE TRIGGER `trg_reservation_insert` BEFORE INSERT ON `reservation` FOR EACH ROW BEGIN
  IF NEW.statut = 'CONFIRMEE' AND EXISTS (
      SELECT 1 FROM reservation r
      WHERE r.idSalle = NEW.idSalle AND r.`date` = NEW.`date`
        AND r.statut = 'CONFIRMEE'
        AND r.heureDebut < NEW.heureFin AND r.heureFin > NEW.heureDebut) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Salle indisponible sur ce creneau';
  END IF;
END
$$
DELIMITER ;
DELIMITER $$
CREATE TRIGGER `trg_reservation_update` BEFORE UPDATE ON `reservation` FOR EACH ROW BEGIN
  IF NEW.statut = 'CONFIRMEE' AND EXISTS (
      SELECT 1 FROM reservation r
      WHERE r.idSalle = NEW.idSalle AND r.`date` = NEW.`date`
        AND r.statut = 'CONFIRMEE' AND r.id <> NEW.id
        AND r.heureDebut < NEW.heureFin AND r.heureFin > NEW.heureDebut) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Salle indisponible sur ce creneau';
  END IF;
END
$$
DELIMITER ;

-- --------------------------------------------------------

--
-- Structure de la table `salle`
--

CREATE TABLE `salle` (
  `id` int(11) NOT NULL,
  `nom` varchar(100) NOT NULL,
  `type` varchar(50) NOT NULL,
  `capacite` int(11) NOT NULL,
  `disponible` tinyint(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `salle`
--

INSERT INTO `salle` (`id`, `nom`, `type`, `capacite`, `disponible`) VALUES
(1, 'Amphi A', 'Amphithéâtre', 200, 1),
(2, 'Salle 101', 'Salle de cours', 40, 1),
(3, 'Salle TP1', 'Salle TP', 25, 1);

-- --------------------------------------------------------

--
-- Structure de la table `utilisateur`
--

CREATE TABLE `utilisateur` (
  `id` int(11) NOT NULL,
  `nom` varchar(100) NOT NULL,
  `email` varchar(150) NOT NULL,
  `motDePasse` varchar(100) NOT NULL,
  `role` enum('ADMIN','USER') NOT NULL DEFAULT 'USER'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `utilisateur`
--

INSERT INTO `utilisateur` (`id`, `nom`, `email`, `motDePasse`, `role`) VALUES
(1, 'Admin', 'admin@ensa.ma', 'admin123', 'ADMIN'),
(2, 'Ahmed', 'ahmed@ensa.ma', 'user123', 'USER'),
(3, 'Sara', 'sara@ensa.ma', 'user123', 'USER');

--
-- Index pour les tables déchargées
--

--
-- Index pour la table `reservation`
--
ALTER TABLE `reservation`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idUtilisateur` (`idUtilisateur`),
  ADD KEY `idSalle` (`idSalle`);

--
-- Index pour la table `salle`
--
ALTER TABLE `salle`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `nom` (`nom`);

--
-- Index pour la table `utilisateur`
--
ALTER TABLE `utilisateur`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `email` (`email`);

--
-- AUTO_INCREMENT pour les tables déchargées
--

--
-- AUTO_INCREMENT pour la table `reservation`
--
ALTER TABLE `reservation`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT pour la table `salle`
--
ALTER TABLE `salle`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT pour la table `utilisateur`
--
ALTER TABLE `utilisateur`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- Contraintes pour les tables déchargées
--

--
-- Contraintes pour la table `reservation`
--
ALTER TABLE `reservation`
  ADD CONSTRAINT `reservation_ibfk_1` FOREIGN KEY (`idUtilisateur`) REFERENCES `utilisateur` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `reservation_ibfk_2` FOREIGN KEY (`idSalle`) REFERENCES `salle` (`id`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;

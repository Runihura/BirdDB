
CREATE DATABASE IF NOT EXISTS AVILIST2026;
USE AVILIST2026;

-- =========================================
-- 1. AVILIST TAXONOMY DATA
-- Import the full AviList CSV into this table
-- =========================================

CREATE TABLE IF NOT EXISTS AviListTaxon (
    sequence_no INT NOT NULL PRIMARY KEY,
    taxon_rank VARCHAR(20),
    taxonomic_order VARCHAR(100),
    family VARCHAR(100),
    family_english_name VARCHAR(255),
    scientific_name VARCHAR(255) NOT NULL,
    authority TEXT,
    bibliographic_details TEXT,
    english_name_avilist VARCHAR(255),
    english_name_clements_v2025 VARCHAR(255),
    english_name_birdlife_v10 VARCHAR(255),
    proposal_number VARCHAR(100),
    decision_summary TEXT,
    range_description TEXT,
    extinct_or_possibly_extinct VARCHAR(100),
    iucn_red_list_category VARCHAR(30),
    birdlife_datazone_url TEXT,
    species_code_cornell_lab VARCHAR(30),
    birds_of_the_world_url TEXT,
    avibaseid VARCHAR(100),
    gender_of_genus VARCHAR(10),
    type_species_of_genus TEXT,
    type_locality TEXT,
    title_of_original_description TEXT,
    original_description_url TEXT,
    protonym VARCHAR(255),

    UNIQUE KEY uq_avlist_scientific_name (scientific_name),
    INDEX idx_avlist_rank (taxon_rank),
    INDEX idx_avlist_order (taxonomic_order),
    INDEX idx_avlist_family (family),
    INDEX idx_avlist_common_name (english_name_avilist)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;


-- =========================================
-- 2. PROJECT BIRD TABLES
-- =========================================

CREATE TABLE IF NOT EXISTS Bird (
    BirdName VARCHAR(255) PRIMARY KEY,
    CommonName VARCHAR(255) NOT NULL,
    Size VARCHAR(100),
    Color VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS Prey (
    PreyName VARCHAR(255) PRIMARY KEY
);

CREATE TABLE IF NOT EXISTS Region (
    RegionId INT AUTO_INCREMENT PRIMARY KEY,
    RegionName VARCHAR(255) NOT NULL,
    Temperature VARCHAR(100),
    Dryness VARCHAR(100),
    Continent VARCHAR(100),
    Country VARCHAR(100),
    State VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS Habitat (
    HabitatId INT AUTO_INCREMENT PRIMARY KEY,
    HabitatName VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS Researcher (
    GuyName VARCHAR(255) PRIMARY KEY
);

CREATE TABLE IF NOT EXISTS Organization (
    OrgName VARCHAR(255) PRIMARY KEY
);


-- =========================================
-- 3. RELATIONSHIP TABLES / JOINS
-- =========================================

-- Birds can eat multiple types of prey.
-- A prey item can be eaten by multiple birds.
CREATE TABLE IF NOT EXISTS Eats (
    BirdName VARCHAR(255) NOT NULL,
    PreyName VARCHAR(255) NOT NULL,

    PRIMARY KEY (BirdName, PreyName),

    FOREIGN KEY (BirdName)
        REFERENCES Bird(BirdName)
        ON DELETE CASCADE
        ON UPDATE CASCADE,

    FOREIGN KEY (PreyName)
        REFERENCES Prey(PreyName)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- Birds can be found in multiple regions.
-- A region can contain multiple birds.
CREATE TABLE IF NOT EXISTS FoundIn (
    BirdName VARCHAR(255) NOT NULL,
    RegionId INT NOT NULL,

    PRIMARY KEY (BirdName, RegionId),

    FOREIGN KEY (BirdName)
        REFERENCES Bird(BirdName)
        ON DELETE CASCADE
        ON UPDATE CASCADE,

    FOREIGN KEY (RegionId)
        REFERENCES Region(RegionId)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- Birds can live in multiple habitats.
-- A habitat can be home to multiple birds.
CREATE TABLE IF NOT EXISTS LivesIn (
    BirdName VARCHAR(255) NOT NULL,
    HabitatId INT NOT NULL,

    PRIMARY KEY (BirdName, HabitatId),

    FOREIGN KEY (BirdName)
        REFERENCES Bird(BirdName)
        ON DELETE CASCADE
        ON UPDATE CASCADE,

    FOREIGN KEY (HabitatId)
        REFERENCES Habitat(HabitatId)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- A bird can be discovered by multiple researchers.
-- A researcher can discover multiple birds.
CREATE TABLE IF NOT EXISTS DiscoveredBy (
    BirdName VARCHAR(255) NOT NULL,
    GuyName VARCHAR(255) NOT NULL,

    PRIMARY KEY (BirdName, GuyName),

    FOREIGN KEY (BirdName)
        REFERENCES Bird(BirdName)
        ON DELETE CASCADE
        ON UPDATE CASCADE,

    FOREIGN KEY (GuyName)
        REFERENCES Researcher(GuyName)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- A researcher can work for multiple organizations.
-- An organization can employ multiple researchers.
CREATE TABLE IF NOT EXISTS WorksFor (
    GuyName VARCHAR(255) NOT NULL,
    OrgName VARCHAR(255) NOT NULL,

    PRIMARY KEY (GuyName, OrgName),

    FOREIGN KEY (GuyName)
        REFERENCES Researcher(GuyName)
        ON DELETE CASCADE
        ON UPDATE CASCADE,

    FOREIGN KEY (OrgName)
        REFERENCES Organization(OrgName)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

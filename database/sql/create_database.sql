CREATE DATABASE IF NOT EXISTS bird_database;

USE bird_database;

CREATE TABLE TaxonomicOrder (
    order_id INT AUTO_INCREMENT PRIMARY KEY,
    order_name VARCHAR(150) NOT NULL UNIQUE
);

CREATE TABLE Family (
    family_id INT AUTO_INCREMENT PRIMARY KEY,
    family_name VARCHAR(150) NOT NULL UNIQUE,
    order_id INT NOT NULL,

    FOREIGN KEY (order_id)
        REFERENCES TaxonomicOrder(order_id)
);

CREATE TABLE Genus (
    genus_id INT AUTO_INCREMENT PRIMARY KEY,
    genus_name VARCHAR(150) NOT NULL UNIQUE,
    family_id INT NOT NULL,

    FOREIGN KEY (family_id)
        REFERENCES Family(family_id)
);

CREATE TABLE IUCNCategory (
    iucn_category_id INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT
);

CREATE TABLE Bird (
    bird_id INT AUTO_INCREMENT PRIMARY KEY,
    scientific_name VARCHAR(255) NOT NULL UNIQUE,
    common_name VARCHAR(255),
    authority TEXT,
    bird_range TEXT,
    extinct_or_possibly_extinct VARCHAR(100),
    genus_id INT NOT NULL,
    iucn_category_id INT,

    FOREIGN KEY (genus_id)
        REFERENCES Genus(genus_id),

    FOREIGN KEY (iucn_category_id)
        REFERENCES IUCNCategory(iucn_category_id),

    INDEX idx_bird_scientific_name (scientific_name),
    INDEX idx_bird_common_name (common_name)
);
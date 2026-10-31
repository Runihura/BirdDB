
import argparse
import csv
import getpass
import os
import sys
from pathlib import Path

import mysql.connector


# --------------------------------------------------
# Project paths and environment configuration
# --------------------------------------------------

PROJECT_ROOT = Path(__file__).resolve().parents[2]


def load_env_file():
    """Load simple KEY=VALUE entries from the project .env file."""
    env_file = PROJECT_ROOT / ".env"

    if not env_file.exists():
        return

    with env_file.open("r", encoding="utf-8") as file:
        for line in file:
            line = line.strip()

            if not line or line.startswith("#") or "=" not in line:
                continue

            key, value = line.split("=", 1)
            key = key.strip()
            value = value.strip().strip('"').strip("'")

            os.environ.setdefault(key, value)


def get_env(*names, default=None):
    for name in names:
        value = os.getenv(name)
        if value:
            return value

    return default


# --------------------------------------------------
# CSV helpers
# --------------------------------------------------

def normalize_header(header):
    """Normalize headers to make capitalization and spaces irrelevant."""
    return "".join(
        character.lower()
        for character in header.strip().lstrip("\ufeff")
        if character.isalnum()
    )


ALIASES = {
    "rank": [
        "RANK",
        "TAXONOMIC RANK",
        "TAXON RANK",
    ],
    "order": [
        "ORDER",
    ],
    "family": [
        "FAMILY",
    ],
    "scientific_name": [
        "SCIENTIFIC NAME",
        "SCIENTIFIC_NAME",
    ],
    "common_name": [
        "ENGLISH NAME: AVILIST",
        "ENGLISH NAME AVILIST",
        "AVILIST ENGLISH NAME",
    ],
    "authority": [
        "AUTHORITY",
    ],
    "bird_range": [
        "RANGE",
    ],
    "extinct_status": [
        "EXTINCT OR POSSIBLY EXTINCT",
        "EXTINCT_OR_POSSIBLY_EXTINCT",
    ],
    "iucn_category": [
        "IUCN RED LIST CATEGORY",
        "IUCN RED LIST CATEGORY (IUCN)",
    ],
}


def read_csv(csv_path):
    """Read the CSV and map its headers to standard internal names."""
    with open(csv_path, "r", encoding="utf-8-sig", newline="") as file:
        sample = file.read(8192)
        file.seek(0)

        try:
            dialect = csv.Sniffer().sniff(sample)
        except csv.Error:
            dialect = csv.excel

        reader = csv.DictReader(file, dialect=dialect)

        if not reader.fieldnames:
            raise ValueError("CSV file has no header row.")

        header_lookup = {
            normalize_header(header): header
            for header in reader.fieldnames
            if header
        }

        columns = {}

        for standard_name, possible_names in ALIASES.items():
            for possible_name in possible_names:
                normalized = normalize_header(possible_name)

                if normalized in header_lookup:
                    columns[standard_name] = header_lookup[normalized]
                    break

        required = [
            "rank",
            "order",
            "family",
            "scientific_name",
        ]

        missing = [name for name in required if name not in columns]

        if missing:
            raise ValueError(
                "CSV is missing required columns: "
                + ", ".join(missing)
                + "\nFound columns: "
                + ", ".join(reader.fieldnames)
            )

        rows = []

        for row in reader:
            cleaned = {}

            for standard_name, original_header in columns.items():
                value = row.get(original_header)
                cleaned[standard_name] = (
                    value.strip() if value else ""
                )

            rows.append(cleaned)

    return rows


def value_or_none(value):
    value = value.strip() if value else ""
    return value if value else None


# --------------------------------------------------
# Taxonomy validation
# --------------------------------------------------

def prepare_taxonomy(rows):
    """
    Build valid order, family, and genus mappings.

    A species is accepted only when its genus row exists
    and its order/family agree with that genus row.
    """

    genus_map = {}
    family_map = {}
    valid_orders = set()

    for row in rows:
        if row["rank"].lower() != "genus":
            continue

        genus_name = row["scientific_name"]
        family_name = row["family"]
        order_name = row["order"]

        if not genus_name or not family_name or not order_name:
            continue

        existing = genus_map.get(genus_name)

        mapping = (family_name, order_name)

        if existing and existing != mapping:
            raise ValueError(
                f"Conflicting taxonomy for genus {genus_name}: "
                f"{existing} versus {mapping}"
            )

        genus_map[genus_name] = mapping
        family_map[family_name] = order_name
        valid_orders.add(order_name)

    species = []
    skipped = 0

    for row in rows:
        if row["rank"].lower() != "species":
            continue

        scientific_name = row["scientific_name"]
        family_name = row["family"]
        order_name = row["order"]

        if not scientific_name or not family_name or not order_name:
            skipped += 1
            continue

        # The first word of a species scientific name is its genus.
        genus_name = scientific_name.split()[0]

        if genus_name not in genus_map:
            skipped += 1
            continue

        expected_family, expected_order = genus_map[genus_name]

        if family_name != expected_family or order_name != expected_order:
            skipped += 1
            continue

        if family_map.get(family_name) != order_name:
            skipped += 1
            continue

        species.append({
            "scientific_name": scientific_name,
            "common_name": value_or_none(row.get("common_name")),
            "authority": value_or_none(row.get("authority")),
            "bird_range": value_or_none(row.get("bird_range")),
            "extinct_status": value_or_none(row.get("extinct_status")),
            "iucn_category": value_or_none(row.get("iucn_category")),
            "genus_name": genus_name,
            "family_name": family_name,
            "order_name": order_name,
        })

    return genus_map, family_map, valid_orders, species, skipped


# --------------------------------------------------
# Database import
# --------------------------------------------------

def import_data(connection, rows):
    genus_map, family_map, orders, species, skipped = prepare_taxonomy(rows)

    cursor = connection.cursor()

    try:
        # Insert orders first.
        cursor.executemany(
            """
            INSERT IGNORE INTO TaxonomicOrder (order_name)
            VALUES (%s)
            """,
            [(name,) for name in sorted(orders)]
        )
        order_inserted = cursor.rowcount

        cursor.execute(
            "SELECT order_id, order_name FROM TaxonomicOrder"
        )
        order_ids = {name: row_id for row_id, name in cursor.fetchall()}

        # Insert families.
        cursor.executemany(
            """
            INSERT IGNORE INTO Family (family_name, order_id)
            VALUES (%s, %s)
            """,
            [
                (family, order_ids[order])
                for family, order in sorted(family_map.items())
            ]
        )
        family_inserted = cursor.rowcount

        cursor.execute(
            "SELECT family_id, family_name FROM Family"
        )
        family_ids = {
            name: row_id for row_id, name in cursor.fetchall()
        }

        # Insert genera.
        cursor.executemany(
            """
            INSERT IGNORE INTO Genus (genus_name, family_id)
            VALUES (%s, %s)
            """,
            [
                (genus, family_ids[family])
                for genus, (family, order) in sorted(genus_map.items())
            ]
        )
        genus_inserted = cursor.rowcount

        cursor.execute(
            "SELECT genus_id, genus_name FROM Genus"
        )
        genus_ids = {
            name: row_id for row_id, name in cursor.fetchall()
        }

        # Insert IUCN categories.
        categories = sorted({
            bird["iucn_category"]
            for bird in species
            if bird["iucn_category"]
        })

        cursor.executemany(
            """
            INSERT IGNORE INTO IUCNCategory (category_name)
            VALUES (%s)
            """,
            [(category,) for category in categories]
        )
        category_inserted = cursor.rowcount

        cursor.execute(
            "SELECT iucn_category_id, category_name FROM IUCNCategory"
        )
        category_ids = {
            name: row_id for row_id, name in cursor.fetchall()
        }

        # Insert birds last.
        bird_values = []

        for bird in species:
            genus_id = genus_ids.get(bird["genus_name"])
            category_id = category_ids.get(bird["iucn_category"])

            if genus_id is None:
                skipped += 1
                continue

            bird_values.append((
                bird["scientific_name"],
                bird["common_name"],
                bird["authority"],
                bird["bird_range"],
                bird["extinct_status"],
                genus_id,
                category_id,
            ))

        cursor.executemany(
            """
            INSERT IGNORE INTO Bird (
                scientific_name,
                common_name,
                authority,
                bird_range,
                extinct_or_possibly_extinct,
                genus_id,
                iucn_category_id
            )
            VALUES (%s, %s, %s, %s, %s, %s, %s)
            """,
            bird_values
        )
        birds_inserted = cursor.rowcount

        connection.commit()

        print("\nImport completed successfully.")
        print("--------------------------------")
        print(f"Orders inserted:     {order_inserted}")
        print(f"Families inserted:   {family_inserted}")
        print(f"Genera inserted:     {genus_inserted}")
        print(f"IUCN categories:     {category_inserted}")
        print(f"Birds inserted:      {birds_inserted}")
        print(f"Bird species valid:  {len(bird_values)}")
        print(f"Species skipped:     {skipped}")
        print("--------------------------------")

    except Exception:
        connection.rollback()
        raise

    finally:
        cursor.close()


# --------------------------------------------------
# Main
# --------------------------------------------------

def main():
    load_env_file()

    parser = argparse.ArgumentParser(
        description="Import AviList taxonomy data into BirdDB."
    )

    parser.add_argument("csv_file", help="Path to the AviList CSV file")
    parser.add_argument("--host", default=get_env("DB_HOST", default="127.0.0.1"))
    parser.add_argument("--port", type=int, default=int(get_env("DB_PORT", default="3306")))
    parser.add_argument(
        "--database",
        default=get_env("DB_NAME", "MYSQL_DATABASE", default="bird_database")
    )
    parser.add_argument(
        "--user",
        default=get_env("DB_USER", "DB_USERNAME", "MYSQL_USER", default="bird_app")
    )
    parser.add_argument(
        "--password",
        default=get_env("DB_PASSWORD", "MYSQL_PASSWORD")
    )

    args = parser.parse_args()

    csv_path = Path(args.csv_file)

    if not csv_path.is_absolute():
        csv_path = Path.cwd() / csv_path

    if not csv_path.exists():
        print(f"CSV file not found: {csv_path}", file=sys.stderr)
        sys.exit(1)

    password = args.password

    if password is None:
        password = getpass.getpass("MySQL password: ")

    try:
        print(f"Reading CSV: {csv_path}")
        rows = read_csv(csv_path)

        print(f"CSV rows read: {len(rows)}")

        connection = mysql.connector.connect(
            host=args.host,
            port=args.port,
            database=args.database,
            user=args.user,
            password=password,
        )

        print(f"Connected to MySQL database: {args.database}")

        try:
            import_data(connection, rows)
        finally:
            connection.close()

    except Exception as error:
        print(f"\nImport failed: {error}", file=sys.stderr)
        sys.exit(1)


if __name__ == "__main__":
    main()

REQUIREMENTS:
    DOCKER
    DOCKER COMPOSE

make your own .env file and edit the credentials
cp .env.example .env

COMPILE AND START SERVICES
sudo docker compose --env-file .env -f database/compose.yaml up --build -d

ONLY BACKEND
sudo docker compose --env-file .env -f database/compose.yaml up -d --build backend

CHECK SERVICES
sudo docker compose --env-file .env -f database/compose.yaml ps

CHECK DB HEALTH ENDPOINT
curl http://localhost:8080/api/health/db

VIEW LOGS IN BACKEND
sudo docker compose --env-file .env -f database/compose.yaml logs --tail=50 backend

STOP APPLICATIONS
sudo docker compose --env-file .env -f database/compose.yaml down

FULL DATABASE IMPORT INSTRUCTIONS
python -m venv .venv
source .venv/bin/activate

python -m pip install -r database/requirements.txt
python database/scripts/import.py database/avilistData/avilist-extended-33698-taxa.csv 

API DOCUMENTATION

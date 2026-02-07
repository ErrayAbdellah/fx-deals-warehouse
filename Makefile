APP_NAME=fx-deals-warehouse
DOCKER_COMPOSE=docker-compose

all: build up

build:
	mvn clean package -DskipTests

up:
	$(DOCKER_COMPOSE) up --build -d

down:
	$(DOCKER_COMPOSE) down

test:
	mvn test -Dtest=FxDealServiceImplTest

logs:
	docker logs -f fx-warehouse-app

db-shell:
	docker exec -it fx-warehouse-db psql -U admin -d fx_deals_db

clean:
	mvn clean
	$(DOCKER_COMPOSE) down -v
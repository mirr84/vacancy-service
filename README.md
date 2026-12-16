# vacancy-service
## mvn spring-boot:run

# Создание новой вакансии
## curl -i -X PUT http://localhost:8080/vacancy -H "Content-Type: application/json" -d '{"name":"Test","description":"Desc","position":"Java","salaryLevel":100000,"requiredExperience":"1 год","city":"Москва"}'

# Добавление подписчика
## curl -X PUT http://localhost:8080/subscriber -H "Content-Type: application/json" -d '{"email": "newuser@example.com","fullName": "Новый Пользователь","city": "Москва","interestedPosition": "Java Developer"}'

# Список вакансий
## http://localhost:8080/subscriber
## http://localhost:8080/vacancy?city=Москва&position=Java
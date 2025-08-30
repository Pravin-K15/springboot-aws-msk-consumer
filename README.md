# Spring Boot Kafka Consumer with AWS MSK IAM Authentication

This project demonstrates how to build a **Spring Boot Kafka Consumer** that connects to an **Amazon MSK (Managed Streaming for Apache Kafka)** cluster using **IAM-based authentication**.

---

## 📌 Features

- Consume messages from an **AWS MSK cluster**.
- Authenticate using **IAM roles** (EC2 instance profile / IAM user / IAM role via STS).
- Externalized configuration (`application.properties`) to keep secrets and broker details outside the JAR.
- Graceful handling of **unauthorized access** or **missing topics**.

---

## ⚙️ Prerequisites

- **Java 17+**
- **Maven** installed
- **AWS MSK Cluster** with IAM access control enabled
- EC2 instance / environment with an IAM role or credentials that have Kafka permissions:
  - `kafka-cluster:Connect`
  - `kafka-cluster:DescribeTopic`
  - `kafka-cluster:ReadData` (for consumer access)

## 📂 Project Structure

```
kafka-consumer-demo/
├── src/main/java/com/kafka/demo/
│ ├── KafkaConsumerConfig.java # Kafka Consumer configuration
│ ├── KafkaConsumerService.java # Kafka listener service
│ └── DemoApplication.java # Spring Boot entrypoint
├── src/main/resources/
│ └── application.properties # Default config (can be overridden externally)
├── pom.xml # Maven dependencies
└── README.md
```

## 🚀 Build & Run

1. Build the JAR (skip tests for faster build)

```
mvn clean package -DskipTests
```

The JAR will be created in:

target/kafka-consumer-demo-0.0.1-SNAPSHOT.jar

2. Externalize Configuration

Instead of embedding sensitive details inside the JAR, create a file (e.g., /home/ec2-user/app/application.properties):

```
server.port=8080
spring.application.name=kafka-demo

# Kafka broker bootstrap servers (IAM-enabled port: 9098)
spring.kafka.bootstrap-servers=<bootstrap-endpoint>

# Consumer group
spring.kafka.consumer.group-id=my-consumer-group
spring.kafka.consumer.auto-offset-reset=earliest
spring.kafka.consumer.key-deserializer=org.apache.kafka.common.serialization.StringDeserializer
spring.kafka.consumer.value-deserializer=org.apache.kafka.common.serialization.StringDeserializer

# IAM authentication
spring.kafka.properties.security.protocol=SASL_SSL
spring.kafka.properties.sasl.mechanism=AWS_MSK_IAM
spring.kafka.properties.sasl.jaas.config=software.amazon.msk.auth.iam.IAMLoginModule required;
spring.kafka.properties.sasl.client.callback.handler.class=software.amazon.msk.auth.iam.IAMClientCallbackHandler

# Application topic
app.kafka.topic=test-topic
```

3. Run with External Config
   java -jar target/kafka-consumer-demo-0.0.1-SNAPSHOT.jar \
    --spring.config.location=/home/ec2-user/app/application.properties

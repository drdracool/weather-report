plugins {
	java
	id("org.springframework.boot") version "4.1.1"
	id("io.spring.dependency-management") version "1.1.7"
	jacoco
}

dependencies {
	implementation("org.springframework.kafka:spring-kafka")
	implementation("org.springframework.boot:spring-boot-starter-kafka")
	testImplementation("org.springframework.boot:spring-boot-starter-kafka-test")
	implementation(project(":core"))
	testImplementation(project(":core"))
	implementation("org.postgresql:postgresql")
	testImplementation("org.junit.jupiter:junit-jupiter-api:6.1.3")
	testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:6.1.3")
	testImplementation("org.testcontainers:testcontainers-junit-jupiter:2.0.5")
	testImplementation("org.testcontainers:testcontainers-postgresql:2.0.5")
	testImplementation("org.testcontainers:testcontainers-kafka:2.0.5")
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
}

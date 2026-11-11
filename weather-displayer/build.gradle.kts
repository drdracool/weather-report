plugins {
	java
	id("org.springframework.boot") version "4.1.1"
	id("io.spring.dependency-management") version "1.1.7"
	jacoco
}

dependencies {
	implementation("org.springframework.boot:spring-boot-starter-thymeleaf")
	implementation("org.webjars:bootstrap:5.3.8")
	testImplementation("org.springframework.boot:spring-boot-starter-thymeleaf-test")
	developmentOnly("org.springframework.boot:spring-boot-devtools")
	implementation(project(":core"))
}

plugins {
	id("java-common-conventions")
}

dependencies {
	implementation("org.springframework.boot:spring-boot-starter-thymeleaf")
	implementation("org.webjars:bootstrap:5.3.8")
	testImplementation("org.springframework.boot:spring-boot-starter-thymeleaf-test")
	developmentOnly("org.springframework.boot:spring-boot-devtools")
	implementation(project(":core"))
}

plugins {
	id("java-common-conventions")
}

tasks.test {
	finalizedBy(tasks.jacocoTestReport) // report is always generated after tests run
}
tasks.jacocoTestReport {
	dependsOn(tasks.test) // tests are required to run before generating the report
}

dependencies {
	implementation(project(":core"))
	implementation("org.postgresql:postgresql")
	testImplementation("org.testcontainers:testcontainers-postgresql")
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
}

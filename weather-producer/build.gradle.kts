plugins {
	java
	id("org.springframework.boot") version "4.1.1"
	id("io.spring.dependency-management") version "1.1.7"
	id("jacoco")
}

jacoco {
	toolVersion = "0.8.15"
	reportsDirectory = layout.buildDirectory.dir("customJacocoReportDir")
}

tasks.withType<Test> {
	finalizedBy(tasks.jacocoTestReport, tasks.jacocoTestCoverageVerification)
}

tasks.jacocoTestReport {
	dependsOn(tasks.test) // tests are required to run before generating the report
	reports {
		xml.required = false
		csv.required = false
		html.outputLocation = layout.buildDirectory.dir("jacocoHtml")
	}
	classDirectories.setFrom(files(classDirectories.files.map {
		fileTree(it) {
			setExcludes(listOf(
				"com/example/weather_producer/config/*",
				"com/example/weather_producer/model/*"
			))
		}
	}))
}

val mockitoAgent = configurations.create("mockitoAgent")

dependencies {
	implementation("org.springframework.boot:spring-boot-starter-kafka")
	implementation("org.springframework.kafka:spring-kafka")
	testImplementation("org.springframework.boot:spring-boot-starter-kafka-test")
	implementation(project(":core"))
	testImplementation("org.testcontainers:testcontainers-junit-jupiter")
	testImplementation("org.testcontainers:testcontainers-kafka")
	implementation("org.wiremock.integrations:wiremock-spring-boot:4.0.9")
	testImplementation("org.mockito:mockito-core:5.+")
	mockitoAgent("org.mockito:mockito-core") { isTransitive = false }
	testImplementation("org.junit.jupiter:junit-jupiter-params:6.0.3")
}

tasks.withType<Test> {
	jvmArgs("-javaagent:${mockitoAgent.asPath}")
	environment["tomorrow.forecast.api.url"] = "http://localhost:8089/weather"
}

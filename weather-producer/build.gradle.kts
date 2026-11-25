plugins {
    id("java-common-conventions")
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

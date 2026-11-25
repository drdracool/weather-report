plugins {
    id("java-common-conventions")
}

val mockitoAgent = configurations.create("mockitoAgent")

dependencies {
    implementation("org.springframework.kafka:spring-kafka")
    implementation(project(":core"))
}

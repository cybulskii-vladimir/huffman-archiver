plugins {
    id("buildlogic.kotlin-application-conventions")
}

dependencies {
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

application {
    mainClass = "AppKt"
}

tasks.test {
    useJUnitPlatform()
}

plugins {
    kotlin("jvm")
}

kotlin {
    jvmToolchain(21)
}


val coroutinesVersion: String by project

val lokiClientVersion: String by project

val webClientVersion: String by project

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:$coroutinesVersion")

    implementation("net.codinux.log.loki:loki-client:$lokiClientVersion")

    api("net.dankito.web:web-client-api:$webClientVersion")
    implementation("net.dankito.web:java-http-client-web-client:$webClientVersion")
    api("net.dankito.datetime:kmp-datetime:$kmpDateTimeVersion")


    testImplementation(kotlin("test"))
}


tasks.test {
    useJUnitPlatform()
}
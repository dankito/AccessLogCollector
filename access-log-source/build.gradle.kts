plugins {
    kotlin("jvm")
}

kotlin {
    jvmToolchain(21)
}


val coroutinesVersion: String by project

val lokiClientVersion: String by project

val webClientVersion: String by project
val kmpDateTimeVersion: String by project
val klfVersion: String by project

val assertKVersion: String by project

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:$coroutinesVersion")

    implementation("net.codinux.log.loki:loki-client:$lokiClientVersion")

    api("net.dankito.web:web-client-api:$webClientVersion")
    api("net.dankito.datetime:kmp-datetime:$kmpDateTimeVersion")

    implementation("net.codinux.log:klf:$klfVersion")


    testImplementation(kotlin("test"))

    testImplementation("com.willowtreeapps.assertk:assertk:$assertKVersion")

    testImplementation("net.dankito.web:java-http-client-web-client:$webClientVersion")
}


tasks.test {
    useJUnitPlatform()
}
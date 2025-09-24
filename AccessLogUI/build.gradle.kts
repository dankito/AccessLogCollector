import com.github.gradle.node.npm.task.NpxTask

plugins {
    kotlin("jvm")
    kotlin("plugin.jpa")
    kotlin("plugin.allopen")

    id("io.quarkus")

    id("com.github.node-gradle.node") version "7.1.0"
}


kotlin {
    jvmToolchain(21)
    
    compilerOptions {
        javaParameters = true
    }
}


val quarkusVersion: String by project

val geoIpDatabaseVersion: String by project
val webClientVersion: String by project

val klfVersion: String by project
val logFormatterVersion: String by project
val lokiLoggerVersion: String by project

val assertKVersion: String by project

dependencies {
    implementation(enforcedPlatform("io.quarkus.platform:quarkus-bom:$quarkusVersion"))

    implementation(project(":access-log-source"))

    implementation("io.quarkus:quarkus-kotlin")

    implementation("io.quarkus:quarkus-rest")
    implementation("io.quarkus:quarkus-rest-jackson")
    implementation("io.quarkus:quarkus-hibernate-validator")
    implementation("io.quarkus:quarkus-websockets-next")

    implementation("io.quarkus:quarkus-cache")
    implementation("io.quarkus:quarkus-caffeine") // otherwise Caffeine cache will not work in native mode

    implementation("jakarta.persistence:jakarta.persistence-api")
    implementation("io.quarkus:quarkus-hibernate-orm")
    implementation("io.quarkus:quarkus-jdbc-postgresql")
    implementation("io.quarkus:quarkus-hibernate-orm-panache-kotlin")

    implementation("io.quarkus:quarkus-smallrye-health")
    implementation("io.quarkus:quarkus-micrometer-registry-prometheus")
    implementation("io.quarkus:quarkus-smallrye-openapi")

    implementation("net.codinux.geoip:geo-ip-rest-api-client:$geoIpDatabaseVersion")
    
//    implementation("net.dankito.web:ktor-web-client:$webClientVersion")
    implementation("net.dankito.web:java-http-client-web-client:$webClientVersion")

    implementation("net.codinux.log:klf-graal:$klfVersion")
    implementation("net.codinux.log:quarkus-log-formatter:$logFormatterVersion")
    implementation("net.codinux.log:quarkus-loki-log-appender:$lokiLoggerVersion")
    implementation("net.codinux.log.kubernetes:codinux-kubernetes-info-retriever:$lokiLoggerVersion")


    testImplementation("io.quarkus:quarkus-junit5")
    testImplementation("io.rest-assured:rest-assured")

    testImplementation("com.willowtreeapps.assertk:assertk:$assertKVersion")
}


tasks.withType<Test> {
    systemProperty("java.util.logging.manager", "org.jboss.logmanager.LogManager")
}

allOpen {
    annotation("jakarta.ws.rs.Path")
    annotation("jakarta.enterprise.context.ApplicationScoped")
    annotation("jakarta.persistence.Entity")
    annotation("io.quarkus.test.junit.QuarkusTest")
}


val buildWebAppTask = tasks.register<NpxTask>("buildWebApp") {
    dependsOn("yarnSetup")
    group = "frontend"
    description = "Transpiles Svelte components to standard JavaScript and CSS files and copies them to src/resources/META-INF/resources"

    workingDir.set(File("$projectDir/src/main/webapp"))

    command.set("bun")
    args.addAll("run", "buildQuarkusDist")
}

tasks.named("processResources") {
    dependsOn(buildWebAppTask)
}

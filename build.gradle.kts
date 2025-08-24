plugins {
    kotlin("jvm")
}


allprojects {
    group = "net.dankito.accesslog"
    version = "1.0.0-SNAPSHOT"

    repositories {
        mavenCentral()
        mavenLocal() // TODO: remove as soon as LokiClient 0.5.1 is released
    }


    ext["projectName"] = "Access Log"
    ext["sourceCodeRepositoryBaseUrl"] = "github.com/dankito/AccessLog"
    ext["projectInceptionYear"] = "2025"

    ext["projectDescription"] = "Fetches and visualizes Nginx Access Logs"
}
plugins {
    kotlin("jvm")
}


allprojects {
    group = "net.dankito.accesslog"
    version = "1.0.0-SNAPSHOT"

    repositories {
        mavenCentral()
    }


    ext["projectName"] = "Access Log"
    ext["sourceCodeRepositoryBaseUrl"] = "github.com/dankito/AccessLog"
    ext["projectInceptionYear"] = "2025"

    ext["projectDescription"] = "Fetches and visualizes Nginx Access Logs"
}
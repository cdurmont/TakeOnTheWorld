import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Builds app/src/main/assets/geo.db from Natural Earth data: ./gradlew :tools:geodata:run
plugins {
    alias(libs.plugins.kotlin.jvm)
    application
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

application {
    mainClass = "net.durmont.takeontheworld.geodata.MainKt"
    // sqlite-jdbc loads a native library: allow it without warnings on recent JDKs.
    applicationDefaultJvmArgs = listOf("--enable-native-access=ALL-UNNAMED")
}

dependencies {
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.sqlite.jdbc)
    testImplementation(libs.junit)
}

tasks.named<JavaExec>("run") {
    val output =
        rootProject.layout.projectDirectory
            .file("app/src/main/assets/geo.db")
            .asFile.path
    val cache =
        layout.buildDirectory
            .dir("natural-earth")
            .get()
            .asFile.path
    args(output, cache)
}

tasks.test {
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}

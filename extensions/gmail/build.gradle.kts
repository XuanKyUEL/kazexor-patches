// Zaxor Gmail Morphe Extension (Android API 26+)

extension {
    name = "extensions/gmail.mpe"
}

val stubsSrcDir = layout.projectDirectory.dir("stubs/src")
val stubsClassesDir = layout.buildDirectory.dir("stubs/classes")
val stubsDir = layout.buildDirectory.dir("stubs")
val stubsJarFile = layout.buildDirectory.file("stubs/guava-stubs.jar")

val compileGmailStubs = tasks.register<JavaCompile>("compileGmailStubs") {
    source = fileTree(stubsSrcDir) { include("**/*.java") }
    destinationDirectory.set(stubsClassesDir)
    classpath = files()
    sourceCompatibility = JavaVersion.VERSION_11.toString()
    targetCompatibility = JavaVersion.VERSION_11.toString()
    options.encoding = "UTF-8"
}

val packageGmailStubs = tasks.register<Jar>("packageGmailStubs") {
    dependsOn(compileGmailStubs)
    from(stubsClassesDir)
    destinationDirectory.set(stubsDir)
    archiveFileName.set("guava-stubs.jar")
}

android {
    namespace = "app.zaxor.extension.gmail"

    sourceSets {
        getByName("main") {
            java.directories.add("../../shared-ui/src/main/java")
        }
    }

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        minSdk = 26
        val bundleVersion = rootProject.version.toString()
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
        buildConfigField("String", "BUNDLE_VERSION", "\"$bundleVersion\"")
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

// Keep Kotlin stdlib out of the plain Java extension dex injected into Gmail.
configurations.matching {
    it.name == "releaseRuntimeClasspath" || it.name == "debugRuntimeClasspath" ||
        it.name == "releaseCompileClasspath" || it.name == "debugCompileClasspath"
}.configureEach {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
    exclude(group = "org.jetbrains", module = "annotations")
}

dependencies {
    compileOnly(files(stubsJarFile) { builtBy(packageGmailStubs) })
    testImplementation(files(stubsJarFile) { builtBy(packageGmailStubs) })
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}

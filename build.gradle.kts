import com.github.spotbugs.snom.Confidence
import com.github.spotbugs.snom.Effort

plugins {
    id("java")
    checkstyle
    id("application")
    id("org.openjfx.javafxplugin") version "0.1.0"
    id("com.github.spotbugs") version "6.5.4"
    jacoco
    id("info.solidsoft.pitest") version "1.15.0"

}

group = "nu.csse.sqe"
version = "1.0"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.junit.platform:junit-platform-engine")
    testImplementation("org.junit.platform:junit-platform-launcher")
    // Source: https://mvnrepository.com/artifact/org.easymock/easymock
    testImplementation("org.easymock:easymock:5.4.0")

}

application {
    mainModule.set("risk")
    mainClass.set("ui.Main")
}

javafx {
    version = "17.0.2"
    modules = listOf("javafx.controls")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(11)
    }
}

tasks.compileJava {
    options.release = 11
}

tasks.test {
    useJUnitPlatform()
}

tasks.withType<Checkstyle>().configureEach {
    reports {
        xml.required = false
        html.required = true
        html.stylesheet = resources.text.fromFile("config/xsl/checkstyle-noframes-severity-sorted.xsl")
    }
}

checkstyle {
    toolVersion = "10.23.0"
    configFile = file("config/checkstyle/sun_checks.xml")
    isIgnoreFailures = false
}

// Use a relaxed Checkstyle config for test sources (allow underscores and magic numbers)
tasks.named<Checkstyle>("checkstyleTest") {
    configFile = file("config/checkstyle/sun_checks_test.xml")
}

// Use the same relaxed rules for the UI package for now.
tasks.named<Checkstyle>("checkstyleMain") {
    exclude("ui/**")
}

tasks.register<Checkstyle>("checkstyleUi") {
    description = "Runs Checkstyle on the UI package."
    group = "verification"
    source = fileTree("src/main/java/ui") {
        include("**/*.java")
    }
    classpath = sourceSets["main"].compileClasspath
    configFile = file("config/checkstyle/sun_check.ui.xml")
}

tasks.named("check") {
    dependsOn("checkstyleUi")
}

tasks.register<Exec>("jlink") {
    dependsOn("jar")
    val imageDir = layout.buildDirectory.dir("image").get().asFile
    val modulePath = listOf(
        "${System.getProperty("java.home")}/jmods",
        configurations.runtimeClasspath.get().asPath,
        "build/libs/sqe-course-project-1.0.jar"
    ).joinToString(File.pathSeparator)
    doFirst {
        if (imageDir.exists()) {
            imageDir.deleteRecursively()
        }
    }
    commandLine(
        "${System.getProperty("java.home")}/bin/jlink",
        "--module-path", modulePath,
        "--add-modules", "risk,javafx.controls,javafx.graphics,javafx.base",
        "--output", imageDir.path,
        "--launcher", "Risk=risk/ui.Main",
        "--strip-debug",
        "--compress", "2",
        "--no-header-files",
        "--no-man-pages"
    )
}
spotbugs {
    ignoreFailures = false
    showStackTraces = true
    showProgress = true
    effort = Effort.DEFAULT
    reportLevel = Confidence.HIGH
    //omitVisitors = listOf("FindNonShortCircuit")
    reportsDir = file("spotbugs")
    //onlyAnalyze = listOf("com.foobar.MyClass", "com.foobar.mypkg.*")
    maxHeapSize = "1g"
    extraArgs = listOf("-nested:false")
    //jvmArgs = listOf("-Duser.language=ja") // set user language to japanese
}

tasks.spotbugsMain {
    reports.create("html") {
        required = true
        outputLocation = layout.buildDirectory.file("reports/spotbugs/spotbugs.html")
        setStylesheet("fancy-hist.xsl")
    }
}
tasks.jacocoTestReport {
    reports {
        xml.required = false
        csv.required = false
        html.outputLocation = layout.buildDirectory.dir("reports/jacoco")
    }
}

tasks.build {
    dependsOn("pitest")
}

tasks.test {
    finalizedBy(tasks.jacocoTestReport) // report is always generated after tests run
    finalizedBy(tasks.pitest)
}
tasks.jacocoTestReport {
    dependsOn(tasks.test) // tests are required to run before generating the report
}

pitest {
    targetClasses = setOf("domain.*", "model.*", "service.*", "controller.*")
    targetTests = setOf("domain.*", "model.*", "service.*", "controller.*")
    excludedClasses = setOf("ui.*", "module-info")
    junit5PluginVersion = "1.2.1"
    pitestVersion = "1.15.0" //not needed when a default PIT version should be used

    threads = 4
    outputFormats = setOf("HTML")
    timestampedReports = false
    testSourceSets.set(listOf(sourceSets.test.get()))
    mainSourceSets.set(listOf(sourceSets.main.get()))
    jvmArgs.set(listOf("-Xmx1024m"))
    useClasspathFile.set(true) //useful with bigger projects on Windows
    fileExtensionsToFilter.addAll("xml")
    exportLineCoverage = true
}

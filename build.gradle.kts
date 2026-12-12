import org.jetbrains.changelog.Changelog
import org.jetbrains.changelog.markdownToHTML

plugins {
    java
    id("org.jetbrains.intellij.platform") version "2.20.1"
    id("org.jetbrains.changelog") version "2.5.0"
}

group = providers.gradleProperty("pluginGroup").get()
version = providers.gradleProperty("pluginVersion").get()

val platformVersion = providers.gradleProperty("platformVersion")
val localIdePath = providers.gradleProperty("localIdePath").orNull

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    compileOnly("org.projectlombok:lombok:1.18.42")
    annotationProcessor("org.projectlombok:lombok:1.18.42")

    intellijPlatform {
        if (localIdePath == null) {
            intellijIdea(platformVersion)
        } else {
            local(localIdePath)
        }
        bundledModule("intellij.platform.ui.jcef")
        bundledModule("intellij.libraries.jcef")
    }
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

tasks.processResources {
    from("LICENSE") {
        into("META-INF")
    }
}

changelog {
    version = providers.gradleProperty("pluginVersion")
    groups.empty()
}

intellijPlatform {
    pluginConfiguration {
        ideaVersion {
            sinceBuild = providers.gradleProperty("pluginSinceBuild")
        }
        description = providers.fileContents(layout.projectDirectory.file("README.md")).asText.map {
            markdownToHTML(it.substringAfter("<!-- Plugin description -->")
                .substringBefore("<!-- Plugin description end -->")
                .trimIndent())
        }
        changeNotes = provider {
            changelog.run {
                renderItem(getOrNull(project.version.toString()) ?: getUnreleased(), Changelog.OutputType.HTML)
            }
        }
    }

    pluginVerification {
        ides {
            current()
        }
    }

    publishing {
        token = providers.environmentVariable("PUBLISH_TOKEN")
        channels = providers.gradleProperty("pluginVersion").map {
            listOf(it.substringAfter('-', "default").substringBefore('.'))
        }
    }
}

val runIdeForUiTests by intellijPlatformTesting.runIde.registering {
    task {
        jvmArgumentProviders += CommandLineArgumentProvider {
            listOf(
                "-Drobot-server.port=8082",
                "-Dide.mac.message.dialogs.as.sheets=false",
                "-Djb.privacy.policy.text=<!--999.999-->",
                "-Djb.consents.confirmation.enabled=false",
            )
        }
    }
    plugins {
        robotServerPlugin()
    }
}

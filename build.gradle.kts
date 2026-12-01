repositories {
  mavenCentral()
  google()
}

plugins {
  alias(libs.plugins.kotlinGradlePlugin) apply false
  alias(libs.plugins.dokka)
  alias(libs.plugins.versionsGradlePlugin)
  alias(libs.plugins.versionCatalogUpdateGradlePlugin)
  alias(libs.plugins.kotlinBinaryCompatibilityPlugin) apply false
}

val documentedProjects = listOf(project(":lib"), project(":lib-jooq"))

subprojects {
  tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
    kotlinOptions {
      jvmTarget = "11"
    }
  }

  tasks.withType<Test> {
    useJUnitPlatform()
  }
}

configure(documentedProjects) {
  apply(plugin = "org.jetbrains.dokka")

  dokka {
    moduleName.set(project.name)
    dokkaPublications.html {
      suppressInheritedMembers.set(true)
      failOnWarning.set(true)
    }
    dokkaSourceSets.configureEach {
      includes.from("module.md")
      sourceLink {
        localDirectory.set(file("src/main/kotlin"))
        remoteUrl.set(uri("https://github.com/block/kfsm/tree/main/${project.name}/src/main/kotlin"))
        remoteLineSuffix.set("#L")
      }
    }
  }
}

dependencies {
  documentedProjects.forEach { dokka(it) }
}

dokka {
  moduleName.set("kfsm")
  moduleVersion.set(project.version.toString())
  dokkaPublications.html {
    includes.from("dokka-docs/Module.md")
  }
}

task("publishToMavenCentral") {
  group = "publishing"
  dependsOn(
    ":lib:publishToMavenCentral",
    ":lib-jooq:publishToMavenCentral"
  )
}

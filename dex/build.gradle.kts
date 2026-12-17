plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.vanniktech.publish)
}

val libVersion = (findProperty("libVersion") as String?) ?: "1.0.3"

mavenPublishing {
    publishToMavenCentral()
    if (providers.gradleProperty("signingInMemoryKey").isPresent) {
        signAllPublications()
    }

    coordinates("gr.indice", "agents.android", libVersion)

    pom {
        name.set("Android Agents")
        description.set("Indice Agents for Android")
        url.set("https://github.com/indice-co/Indice.Agents.Android")

        licenses {
            license {
                name.set("MIT License")
                url.set("https://opensource.org/licenses/MIT")
            }
        }
        developers {
            developer {
                id.set("indice-co")
                name.set("Indice")
                url.set("https://www.indice.gr")
            }
        }
        scm {
            url.set("https://github.com/indice-co/Indice.Agents.Android")
            connection.set("scm:git:git://github.com/indice-co/Indice.Agents.Android.git")
            developerConnection.set("scm:git:ssh://git@github.com/indice-co/Indice.Agents.Android.git")
        }
    }
}

android {
    namespace = "gr.indice.agents.dex"

    group = "gr.indice.agents"
    version = "1.0.3"

//    publishing {
//        singleVariant("release") {
//            withSourcesJar()
//        }
//    }
//
//    afterEvaluate {
//        publishing {
//            publications {
//                register<MavenPublication>("release") {
//                    from(components["release"])
//                    groupId = project.group.toString()
//                    artifactId = "dex"
//                    version = project.version.toString()
//                }
//            }
//        }
//    }

    compileSdk {
        version = release(37){
            minorApiLevel = 1
        }
    }

    defaultConfig {
        minSdk = 26
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            consumerProguardFiles("proguard-rules.pro")
        }
    }

}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.kotlinx.serialization.json)

    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.coil.svg)
    implementation(libs.coil.gif)

    // Paging
    implementation(libs.androidx.paging.runtime.ktx)
    implementation(libs.androidx.paging.compose)

    implementation(libs.bundles.retrofit)
    implementation(libs.okhttp.logging)
    implementation(libs.bundles.moshi)

    implementation(libs.common.mark)
}
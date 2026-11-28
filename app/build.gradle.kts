import com.android.build.api.variant.impl.VariantOutputImpl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.io.File
import java.io.Serializable
import java.io.StringReader
import java.nio.channels.FileChannel
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.nio.file.StandardOpenOption
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.androidHilt)
}

class SaveSignedReleaseVersion(
    private val filePath: String,
    private val previousCode: Int,
    private val previousName: String,
    private val previousFlavor: String,
    private val newCode: Int,
    private val newName: String,
    private val newFlavor: String,
) : Action<Task>, Serializable {
    override fun execute(task: Task) {
        val file = File(filePath)
        val lockFile = File(file.parentFile, ".gradle/easy-vpn-version.lock")
        lockFile.parentFile.mkdirs()
        FileChannel.open(lockFile.toPath(), StandardOpenOption.CREATE, StandardOpenOption.WRITE).use { channel ->
            channel.lock().use {
                val current = Properties().apply { file.inputStream().use(::load) }
                if (current.getProperty("VERSION_CODE") != previousCode.toString() ||
                    current.getProperty("VERSION_NAME") != previousName ||
                    current.getProperty("LAST_FLAVOR") != previousFlavor
                ) {
                    throw GradleException("The release version changed during this build. Run the signed build again.")
                }

                val temporary = Files.createTempFile(file.parentFile.toPath(), ".easy-vpn-version-", ".tmp")
                try {
                    Files.writeString(
                        temporary,
                        "VERSION_CODE=$newCode\nVERSION_NAME=$newName\nLAST_FLAVOR=$newFlavor\n",
                    )
                    try {
                        Files.move(
                            temporary,
                            file.toPath(),
                            StandardCopyOption.ATOMIC_MOVE,
                            StandardCopyOption.REPLACE_EXISTING,
                        )
                    } catch (_: AtomicMoveNotSupportedException) {
                        Files.move(temporary, file.toPath(), StandardCopyOption.REPLACE_EXISTING)
                    }
                } finally {
                    Files.deleteIfExists(temporary)
                }
                task.logger.lifecycle("Signed release version: $newName ($newCode)")
            }
        }
    }
}

val versionFile = rootProject.layout.projectDirectory.file("version.properties")
val versionProperties = Properties().apply {
    load(StringReader(providers.fileContents(versionFile).asText.get()))
}
val currentVersionCode = versionProperties.getProperty("VERSION_CODE")?.toIntOrNull()
    ?.takeIf { it in 1..2_100_000_000 }
    ?: error("VERSION_CODE in version.properties must be between 1 and 2100000000.")
val currentVersionName = versionProperties.getProperty("VERSION_NAME")
    ?: error("VERSION_NAME is missing from version.properties.")
val versionParts = Regex("""(\d+)\.(\d+)\.(\d+)""").matchEntire(currentVersionName)
    ?: error("VERSION_NAME in version.properties must use major.minor.patch.")
val lastFlavor = versionProperties.getProperty("LAST_FLAVOR")
    ?: error("LAST_FLAVOR is missing from version.properties.")
check(lastFlavor in setOf("none", "dev", "prod")) {
    "LAST_FLAVOR in version.properties must be none, dev, or prod."
}

val injectedProperties = gradle.startParameter.projectProperties.keys +
    gradle.startParameter.systemPropertiesArgs.keys
val signedByStudio = "android.injected.invoked.from.ide" in injectedProperties &&
    injectedProperties.any { it.startsWith("android.injected.signing.") }
val requestedTask = gradle.startParameter.taskNames.singleOrNull()?.removePrefix(":app:")
val signedApkFlavor = if (signedByStudio) {
    requestedTask?.let { Regex("""assemble(Dev|Prod)Release""").matchEntire(it) }
        ?.groupValues?.get(1)?.lowercase()
} else {
    null
}
val signedProdBundle = signedByStudio && requestedTask == "bundleProdRelease"
val incrementName = signedApkFlavor != null && (lastFlavor == "none" || lastFlavor == signedApkFlavor)
val nextVersionCode = if (signedProdBundle) {
    check(currentVersionCode < 2_100_000_000) { "VERSION_CODE has reached the Google Play limit." }
    currentVersionCode + 1
} else {
    currentVersionCode
}
val nextVersionName = if (incrementName) {
    val (major, minor, patch) = versionParts.destructured
    val patchNumber = patch.toLongOrNull()?.takeIf { it < Long.MAX_VALUE }
        ?: error("The patch version is too large to increment.")
    "$major.$minor.${patchNumber + 1}"
} else {
    currentVersionName
}
val nextFlavor = when {
    signedApkFlavor == null -> lastFlavor
    incrementName -> signedApkFlavor
    else -> "none"
}

// Release signing secrets live outside VCS: keystore.properties (gitignored)
// or RELEASE_* environment variables in CI.
val keystoreProperties = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

fun signingValue(property: String, environment: String): String? =
    keystoreProperties.getProperty(property) ?: System.getenv(environment)

val releaseStorePath = signingValue("storeFile", "RELEASE_STORE_FILE")

val releaseSigningIssue: String? = when {
    releaseStorePath == null ->
        "keystore.properties not found and RELEASE_STORE_FILE is not set"
    !rootProject.file(releaseStorePath).exists() ->
        "keystore file not found: $releaseStorePath"
    signingValue("storePassword", "RELEASE_STORE_PASSWORD") == null ->
        "storePassword is not set"
    signingValue("keyAlias", "RELEASE_KEY_ALIAS") == null ->
        "keyAlias is not set"
    signingValue("keyPassword", "RELEASE_KEY_PASSWORD") == null ->
        "keyPassword is not set"
    else -> null
}

// Android Studio's "Generate Signed App Bundle or APK" injects its own signing
// properties, so a missing keystore.properties must not block that flow.
val ideSigningInjected = project.hasProperty("android.injected.signing.store.file")
val releaseSigningAvailable = releaseSigningIssue == null || ideSigningInjected

android {
    namespace = "com.yasliks.easy_hiddify_vpn"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.yasliks.easy_hiddify_vpn"
        minSdk = 26
        targetSdk = 37
        versionCode = nextVersionCode
        versionName = nextVersionName

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        ndk {
            abiFilters.addAll(setOf("armeabi-v7a", "arm64-v8a"))
        }

        packaging {
            jniLibs {
                useLegacyPackaging = true
            }
        }
    }

    androidResources {
        generateLocaleConfig = true
        localeFilters += listOf("en", "ru", "fr", "zh", "it", "es")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    signingConfigs {
        getByName("debug") { }
        create("release") {
            if (releaseSigningIssue == null) {
                storeFile = rootProject.file(requireNotNull(releaseStorePath))
                storePassword = signingValue("storePassword", "RELEASE_STORE_PASSWORD")
                keyAlias = signingValue("keyAlias", "RELEASE_KEY_ALIAS")
                keyPassword = signingValue("keyPassword", "RELEASE_KEY_PASSWORD")
            } else if (!ideSigningInjected) {
                // Keep the signing config non-empty so packaging fails loudly
                // instead of silently producing an unsigned release APK.
                // This is configuration-cache safe (no task actions/script refs).
                storeFile = rootProject.file(
                    "MISSING_RELEASE_KEYSTORE__see_keystore.properties.example",
                )
            }
        }
    }

    flavorDimensions += "server"

    productFlavors {
        create("dev") {
            dimension = "server"
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-dev"

            buildConfigField("boolean", "IS_PROD", "false")
//            buildConfigField("String", "BASE_URL", "")
        }

        create("prod") {
            dimension = "server"

            buildConfigField("boolean", "IS_PROD", "true")
//            buildConfigField("String", "BASE_URL", "")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        getByName("debug") {
            signingConfig = signingConfigs.getByName("debug")
            isMinifyEnabled = false
            val debugProperties = Properties().apply {
                val propertiesFile = rootProject.file("local.properties")
                if (propertiesFile.isFile) propertiesFile.inputStream().use { load(it) }
            }
            listOf("vless_serv", "ss_serv", "trojan").forEach { key ->
                buildConfigField("String", key, groovy.json.JsonOutput.toJson(debugProperties.getProperty(key, "")))
            }
        }
    }
}

val releasePackagingRequested = gradle.startParameter.taskNames.any { task ->
    val name = task.substringAfterLast(':')
    (name.startsWith("assemble") || name.startsWith("bundle") || name.startsWith("package")) &&
        name.contains("Release", ignoreCase = true)
}

if (releasePackagingRequested && !releaseSigningAvailable) {
    error(
        "Release signing is not configured: $releaseSigningIssue. " +
            "Create keystore.properties in the project root (see keystore.properties.example) " +
            "or set RELEASE_STORE_FILE, RELEASE_STORE_PASSWORD, RELEASE_KEY_ALIAS, RELEASE_KEY_PASSWORD.",
    )
}

if (signedApkFlavor != null || signedProdBundle) {
    tasks.matching { it.name == requestedTask }.configureEach {
        doLast(
            "saveSignedReleaseVersion",
            SaveSignedReleaseVersion(
                filePath = versionFile.asFile.absolutePath,
                previousCode = currentVersionCode,
                previousName = currentVersionName,
                previousFlavor = lastFlavor,
                newCode = nextVersionCode,
                newName = nextVersionName,
                newFlavor = nextFlavor,
            ),
        )
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.kotlinx.collections.immutable)
    implementation(libs.coil.compose)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    implementation(libs.hilt)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    ksp(libs.hilt.compiler)

    implementation(libs.androidx.datastore)
    implementation(libs.androidx.datastore.core)

    implementation(project(":database"))
    // external dependence
    implementation(project(":easy_hiddify_lib"))
}

androidComponents {
    onVariants { variant ->
        variant.outputs.forEach { output ->
            val date = SimpleDateFormat("dd-MM-yy").format(Date())
            val versionName = output.versionName.get()
            val regexVersion = Regex("\\d*\\.\\d*\\.\\d*")
            val mainVersion = regexVersion.find(versionName)?.value ?: versionName

            val apkName = "easy_vpn_${variant.name}_v${mainVersion}_${date}.apk"
            (output as VariantOutputImpl).outputFileName = apkName
        }
    }
}

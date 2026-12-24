plugins {
    id("com.android.application")
}

val configuredWebsiteUrl = providers.gradleProperty("websiteUrl").orNull.orEmpty()
require(configuredWebsiteUrl.isBlank() || configuredWebsiteUrl.startsWith("http://", ignoreCase = true) || configuredWebsiteUrl.startsWith("https://", ignoreCase = true)) {
    "websiteUrl must use http:// or https:// for local or remote server access."
}

android {
    namespace = "vn.trongthanh.quanlytiendien"
    compileSdk = 35

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        applicationId = "vn.trongthanh.quanlytiendien"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        buildConfigField("String", "WEBSITE_URL", "\"${configuredWebsiteUrl.replace("\\", "\\\\").replace("\"", "\\\"")}\"")
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}

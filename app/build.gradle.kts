// app/build.gradle
// app/build.gradle  (MODULE FILE)

plugins {
    // ❌ id() 'com.android.application'
    // ✅ correct:
    id(
        id = TODO()
    ) 'com.android.application'
    id(
        id = TODO()
    ) 'org.jetbrains.kotlin.android'
}

android {
    namespace 'com.example.hershieldapp'
    compileSdk 34

    defaultConfig {
        applicationId "com.example.hershieldapp"
        minSdk 24
        targetSdk 34
        versionCode 1
        versionName "1.0"

        testInstrumentationRunner "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            minifyEnabled false
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
        }
    }

    compileOptions {
        // ❌ you had both properties on one line
        // ✅ must be separate lines
        sourceCompatibility JavaVersion.VERSION_1_8
                targetCompatibility JavaVersion.VERSION_1_8
    }

    kotlinOptions {
        jvmTarget = '1.8'
    }
    sourceSets {
        getByName("main") {
            java {
                srcDirs("src\\main\\java", "src\\main\\java\\2")
            }
        }
    }
}

dependencies {
    // parentheses are optional, but keep simple
    implementation 'androidx.core:core-ktx:1.12.0'
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'com.google.android.material:material:1.10.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'

    // Location
    // ❌ you had: '...:21.0.1' [web:16] and extra () → invalid Groovy
    implementation 'com.google.android.gms:play-services-location:21.0.1'

    // Tests
    testImplementation 'junit:junit:4.13.2'
    androidTestImplementation 'androidx.test.ext:junit:1.1.5'
    androidTestImplementation 'androidx.test.espresso:espresso-core:3.5.1'
}


# Person Json

Bu proje, Android uygulamalarında Gradle’ın derleme sürecindeki rolünü ve proje yapılandırmasının nasıl düzenlendiğini incelemek amacıyla hazırlanmıştır. Uygulama ayrıca Gson kullanarak `Person` nesnelerini JSON biçimine dönüştürür ve JSON verisini tekrar nesne listesi olarak okur.

## Gradle

Gradle, projelerin derlenmesi, bağımlılıklarının çözülmesi ve paketlerinin oluşturulması için kullanılan bir build otomasyon aracıdır. Yalnızca Android projelerinde kullanılmaz.

Android Studio, projeyi senkronize etmek ve derleme görevlerini çalıştırmak için Gradle ile entegre çalışır. Aynı Gradle görevleri terminalden veya CI ortamından da Gradle Wrapper aracılığıyla çalıştırılabilir.

Gradle; kaynak kodunu derleyip uygulama paketlerini oluşturmanın yanında, projede tanımlanan eklenti ve kütüphanelerin sürümlerini çözer ve gerekli dosyaları depolardan indirir. Android Studio’nun kod tamamlama ve hata gösterimi ise IDE özellikleridir; Gradle derleme yapılandırmasını ve görevlerini sağlar.

Bu projede Gradle yapılandırması Kotlin DSL ile yazılmıştır. `.gradle.kts` uzantısı, build script'lerinin Kotlin sözdizimini kullandığını gösterir.

## Proje Yapısı ve Gradle Dosyaları

Android Studio, proje dosyalarını **Android** veya **Project** gibi farklı görünümlerde sunabilir.

<p align="center">
  <img src="./screenshots/gradle-scripts.png" alt="Android Studio'daki Gradle Scripts görünümü" width="700" />
</p>

Android görünümü Gradle dosyalarını “Gradle Scripts” başlığı altında gruplayabilir. Bu, IDE’nin dosyaları gösterme biçimidir; dosyaların fiziksel konumu değişmez.

### `settings.gradle.kts`

Bu dosya, Gradle build’inin hangi projeler ve modüllerden oluştuğunu, eklentilerin ve bağımlılıkların hangi depolardan çözüleceğini tanımlar.

```kotlin
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Person Json"
include(":app")
```

- `pluginManagement.repositories`: Gradle eklentilerinin aranacağı depoları belirler.
- `dependencyResolutionManagement.repositories`: Uygulama kütüphanelerinin aranacağı depoları belirler.
- `FAIL_ON_PROJECT_REPOS`: Modüllerin ayrı repository tanımlamasını engeller; depolar merkezi olarak burada yönetilir.
- `rootProject.name`: Kök projenin adını belirtir.
- `include(":app")`: `app` modülünü build’e ekler.

Projede Android Gradle Plugin’i uygulama modülünde kullanılır. Plugin sürümü `gradle/libs.versions.toml` içindeki version catalog’da tanımlanır.

### Kök `build.gradle.kts`

Kök build dosyası, alt modüller için eklenti sürümlerini ve ortak build yapılandırmasını yönetmek amacıyla kullanılır.

```kotlin
plugins {
    alias(libs.plugins.android.application) apply false
}
```

`apply false`, eklenti referansını kök build’de tanımlar fakat kök projeye uygulamaz. Android uygulama eklentisi, kullanıldığı `app` modülünde uygulanır.

### `app/build.gradle.kts`

Uygulama modülüne ait Android ayarları, eklentiler, sürüm bilgileri ve bağımlılıklar bu dosyada tanımlanır.

```kotlin
plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.zulalnb.personjson"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.zulalnb.personjson"
        minSdk = 23
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }
}
```

- `namespace`: Modüldeki üretilen Android sınıfları ve kaynaklar için namespace’i belirler.
- `applicationId`: Cihaza kurulacak uygulamanın kimliğidir; mağaza dağıtımında uygulamayı tanımlar.
- `compileSdk`: Derleme sırasında kullanılacak Android SDK API seviyesini belirler.
- `minSdk`: Uygulamanın desteklediği en düşük Android API seviyesidir.
- `targetSdk`: Uygulamanın test edildiği ve uyum sağlamayı hedeflediği Android API seviyesini belirtir.
- `versionCode`: Uygulama sürümünün sayısal değeridir.
- `versionName`: Kullanıcılara gösterilebilen sürüm adıdır.

`compileSdk`, `minSdk` ve `targetSdk` farklı amaçlara sahiptir; aynı değeri kullanmaları gerekmez. Bu projede `compileSdk` ve `targetSdk` 37, `minSdk` ise 23’tür.

Modülde Java kaynak ve hedef uyumluluğu 11 olarak ayarlanmıştır. `release` build türünde Android optimizasyonu etkinleştirilmiştir.

## `gradle/libs.versions.toml`: Version Catalog

Gradle Version Catalog, eklenti ve bağımlılık tanımlarını merkezi bir TOML dosyasında tutar. Gradle, `gradle/libs.versions.toml` dosyasını otomatik olarak tanır ve içindeki takma adlar için type-safe erişim noktaları üretir.

Projede eklenti ve Gson sürüm tanımları şu dosyada bulunur:

```toml
[versions]
agp = "9.5.3"
gson = "2.15.0"

[libraries]
gson = { module = "com.google.code.gson:gson", version.ref = "gson" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
```

Modül build dosyasında bu tanımlar şu şekilde kullanılır:

```kotlin
plugins {
    alias(libs.plugins.android.application)
}

dependencies {
    implementation(libs.gson)
}
```

`libs.plugins.android.application` ve `libs.gson`, catalog içindeki takma adlardan üretilen erişim biçimleridir. Sürümü güncellemek için ilgili değeri catalog’da değiştirmek yeterlidir.

Version Catalog sürüm bilgisini merkezi olarak tutar; tek başına bir sürümü her koşulda zorunlu kılmaz. Bağımlılık grafiği ve başka sürüm kısıtları çözümleme sonucunu etkileyebilir.

## Bağımlılık Yönetimi

Bir modülün ihtiyaç duyduğu harici kütüphaneler `dependencies` bloğunda tanımlanır. Gradle, `settings.gradle.kts` dosyasında tanımlı depolardan kütüphaneleri çözümler.

Projede AndroidX bileşenleri, Material Components, Gson ve test kütüphaneleri bulunur.

- `implementation`: Uygulamanın derleme ve çalışma zamanında ihtiyaç duyduğu bağımlılığı ekler.
- `testImplementation`: Yerel JVM birim testlerinde kullanılan bağımlılıkları ekler.
- `androidTestImplementation`: Android cihazı veya emülatör üzerinde çalışan testlerin bağımlılıklarını ekler.

Eski projelerde `compile` yapılandırması görülebilir. Güncel Android projelerinde modülün kullanım amacına göre `implementation` veya kütüphane API’sini tüketicilere açmak gerektiğinde `api` tercih edilir.

## Gradle Wrapper

Gradle Wrapper, build’in projede belirlenmiş Gradle sürümüyle çalışmasını sağlar. Geliştiricilerin ve CI ortamlarının aynı Gradle sürümünü kullanmasına yardımcı olur; sistemde ayrıca Gradle kurulu olmasını gerektirmez.

Wrapper dosyaları:

- `gradlew`: macOS ve Linux için çalıştırma betiği.
- `gradlew.bat`: Windows için çalıştırma betiği.
- `gradle/wrapper/gradle-wrapper.properties`: Kullanılacak Gradle dağıtımını ve Wrapper indirme ayarlarını belirtir.
- `gradle/wrapper/gradle-wrapper.jar`: Wrapper’ın Gradle dağıtımını başlatan dosyasıdır.

Bu projede `gradle-wrapper.properties`, Gradle 9.9.3 dağıtımını işaret eder. Android Gradle Plugin sürümü de Version Catalog’da tutulur; Wrapper ve Android Gradle Plugin sürümleri birbiriyle uyumlu olmalıdır.

Debug APK oluşturmak için proje kök dizininde şu görev çalıştırılabilir:

```bash
./gradlew :app:assembleDebug
```

Windows’ta:

```bat
gradlew.bat :app:assembleDebug
```

Gradle görevleri kod tamamlama veya Android Studio’nun canlı editör analizinden farklıdır. Bu komut, yapılandırılmış modülde debug APK üretme görevini çalıştırır.

## `gradle.properties`

`gradle.properties`, Gradle çalıştırma ayarlarını ve proje genelindeki Gradle özelliklerini tutar. Projede JVM bellek ayarı, Configuration Cache kullanımı ve Kotlin kod stili tercihi tanımlanmıştır.

```properties
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
org.gradle.configuration-cache=true
kotlin.code.style=official
```

- `org.gradle.jvmargs`: Gradle JVM süreci için bellek ve diğer JVM seçeneklerini belirler.
- `org.gradle.configuration-cache`: Uygun build’lerde yapılandırma aşamasının yeniden kullanılmasına yardımcı olur.
- `kotlin.code.style`: Kotlin kod biçimlendirme tercihini belirtir.

Bu dosya `local.properties` ile aynı amaçta değildir. Gradle build ayarları proje genelinde `gradle.properties` içinde tutulabilir.

## `local.properties`

`local.properties`, Android SDK gibi geliştirici bilgisayarına özgü araçların konumunu belirtir. Android Studio tarafından oluşturulur ve genellikle sürüm kontrolüne eklenmez; çünkü `sdk.dir` yolu bilgisayara göre değişebilir.

```properties
sdk.dir=/Users/zulalnb/Library/Android/sdk
```

Android Studio SDK'yı bulamazsa bu dosyadaki `sdk.dir` değerini kontrol edin. Kendi bilgisayarınızdaki Android SDK konumunu bu değere yazın.

## Gson Örneği

`PersonJson` uygulaması iki örnek `Person` nesnesi oluşturur ve Gson ile bunları JSON dizgesine dönüştürür. Ardından `TypeToken` kullanarak JSON dizgesini tekrar `ArrayList<Person>` türüne çevirir. Sonuçlar Logcat’e yazdırılır.

Bu bölüm, Gson’ın uygulama kodunda kullanılabilmesi için `libs.versions.toml` içine bağımlılık tanımlanmasını ve `app/build.gradle.kts` içindeki `implementation(libs.gson)` satırını göstermektedir.

## Uygulama Akışı

1. Gradle Wrapper, build için tanımlanmış Gradle sürümünü çalıştırır.
2. Gradle, eklenti ve bağımlılık sürümlerini Version Catalog’dan okur.
3. `settings.gradle.kts`, `:app` modülünü ve bağımlılık depolarını belirler.
4. `app/build.gradle.kts`, Android uygulama modülünün SDK ve build ayarlarını uygular.
5. Gradle, kaynak kodunu ve bağımlılıkları kullanarak uygulama paketini üretir.
6. Uygulama çalıştığında Gson, `Person` listesini JSON’a ve tekrar nesne listesine dönüştürür.

## Kullanılan Teknolojiler

- Kotlin
- Gradle 9.9.3 Wrapper
- Gradle Kotlin DSL
- Android Gradle Plugin
- Gradle Version Catalog
- Android SDK
- Gson
- AndroidX
- Material Components

## Öğrenme Kazanımları

- Gradle’ın Android build sürecindeki rolünü anlama.
- Android Studio ile Gradle’ın görevlerini birbirinden ayırt etme.
- `settings.gradle.kts`, kök build dosyası ve modül build dosyasının sorumluluklarını tanıma.
- Android SDK, application ID ve uygulama sürüm bilgilerini yapılandırma.
- Version Catalog ile plugin ve bağımlılık sürümlerini merkezi olarak yönetme.
- `implementation`, `testImplementation` ve `androidTestImplementation` kullanımlarını tanıma.
- Gradle Wrapper ile belirlenmiş Gradle sürümünü çalıştırma.
- `gradle.properties` ve `local.properties` dosyalarının amaçlarını ayırt etme.

## Kaynaklar

- [Gradle Kullanım Kılavuzu](https://docs.gradle.org/current/userguide/userguide.html)
- [Gradle Wrapper](https://docs.gradle.org/current/userguide/gradle_wrapper.html)
- [Gradle Version Catalogs](https://docs.gradle.org/current/userguide/version_catalogs.html)
- [Gradle bağımlılık yönetimi](https://docs.gradle.org/current/userguide/dependency_management_basics.html)
- [Android Gradle Plugin hakkında](https://developer.android.com/build/releases/about-agp)
- [Android build yapılandırması](https://developer.android.com/build/gradle-build-overview)
- [Gson](https://github.com/google/gson)
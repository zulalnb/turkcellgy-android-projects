# Android Studio ile Çalışma Alanı

Android uygulaması geliştirmek için Android Studio kullanmak zorunlu değildir. Kotlin ve XML dosyaları farklı bir metin düzenleyicide (*text editor*) hazırlanabilir; proje Gradle komutlarıyla derlenip bir cihaza kurulabilir. Ancak bu işlemleri elle yönetmek daha fazla adım ve araç bilgisi gerektirir.

Android Studio, Android geliştirme sürecini tek bir ortamda yürütmeyi kolaylaştırır. Kod yazma, arayüzü inceleme, projeyi derleme, uygulamayı cihazda çalıştırma ve hataları araştırma araçlarını bir araya getirir. Android Studio’nun Android geliştirme özellikleri arasında Gradle tabanlı derleme sistemi (*Gradle-based build system*), emülatör (*Android Emulator*), kod düzenleyici (*code editor*) ve hata ayıklama araçları (*debugging tools*) bulunur. [Android Studio’ya genel bakış](https://developer.android.com/studio/intro)

## Kod Düzenleyici (Code Editor)

Android Studio’nun kod düzenleyicisi (*code editor*), Kotlin, Java, XML ve Gradle dosyalarını yazıp düzenlemek için kullanılır. Sözdizimi renklendirme (*syntax highlighting*), kod tamamlama (*code completion*), sınıflar ve semboller arasında gezinme (*navigation*), yeniden adlandırma (*rename refactoring*) gibi kodu daha rahat okumaya ve değiştirmeye yarayan özellikler sunar.

Kod tamamlama ve analiz araçları (*code analysis tools*), yazarken ilgili önerileri gösterir ve bazı sorunları henüz uygulamayı çalıştırmadan fark etmeye yardımcı olur. Bu öneriler geliştirme hızını artırabilir; ancak kodun doğru çalıştığını tek başına kanıtlamaz.

## Arayüz Tasarımı ve Önizleme (Layout Design and Preview)

XML tabanlı arayüzlerde Android Studio’nun düzen düzenleyicisi (*Layout Editor*) tasarımları görsel olarak incelemeye ve düzenlemeye yardımcı olur. Jetpack Compose arayüzlerinde önizleme (*Preview*) araçları, arayüzün tasarım zamanındaki görünümünü görmeyi sağlar.

Önizleme, uygulamanın gerçek cihazdaki davranışını her koşulda temsil etmeyebilir. Farklı ekran boyutlarını ve etkileşimleri emülatörde (*emulator*) veya fiziksel cihazda (*physical device*) da kontrol etmek gerekir.

## Derleme ve Gradle (Build and Gradle)

Android Studio derleme sürecini (*build process*) Gradle üzerinden yürütür. Gradle; kaynak kodları ve kaynak dosyalarını işleyerek uygulamayı derler (*compile*), bağımlılıkları yönetir (*dependency management*) ve kurulabilir çıktılar oluşturur. Android Studio’daki Derleme penceresi (*Build tool window*), derleme görevlerini (*build tasks*), hataları ve derleme sonuçlarını incelemeye yarar. [Uygulamayı derleme ve çalıştırma](https://developer.android.com/studio/run)

Android Studio kodu her değişiklikte otomatik olarak bütünüyle derlemez. Kod analizi ve editör uyarıları (*editor inspections*) yazım sırasında çalışabilir; tam derleme ise derleme veya çalıştırma işlemi başlatıldığında yapılır. Projenin derleme ayarları Gradle dosyalarında tanımlanır.

## Uygulamayı Çalıştırma (Run)

Uygulamayı Android Studio üzerinden bir emülatöre veya USB ya da kablosuz hata ayıklama (*wireless debugging*) ile bağlanmış fiziksel cihaza yükleyip çalıştırabilirsiniz. Çalıştırma yapılandırması (*run configuration*); hangi modülün, derleme çeşidinin (*build variant*) ve hedef cihazın kullanılacağını belirler.

Emülatörler, farklı Android sürümlerini ve cihaz profillerini fiziksel cihaz bulundurmadan denemeyi sağlar. Android Studio’da sanal cihaz oluşturma ve yönetme aracı Cihaz Yöneticisi (*Device Manager*) olarak adlandırılır; eski kaynaklarda bu işlev için AVD Manager adına rastlanabilir. AVD, Android Virtual Device ifadesinin kısaltmasıdır.

## Hata Ayıklama (Debugging)

Android Studio Hata Ayıklayıcısı (*Debugger*), uygulama çalışırken kodu adım adım izlemeyi sağlar. Kesme noktası (*breakpoint*) ekleyerek belirli bir satırda durabilir; değişkenlerin değerlerini (*variable values*), çağrı akışını (*call stack*) ve uygulamanın o noktadaki durumunu inceleyebilirsiniz.

Bu yaklaşım, uygulama çökmediği halde beklenmeyen sonuç üreten mantık hatalarını (*logic errors*) bulmaya yardımcı olur. Hata ayıklayıcı, uygulama çalışırken görülen davranışı analiz eder; her hata türünü kendiliğinden tespit etmez.

## Logcat

Logcat, emülatör veya bağlı cihazdan gelen uygulama ve sistem günlüklerini (*logs*) gerçek zamanlı gösterir. Uygulama koduna eklenen `Log` çıktıları, hata mesajları ve istisna kayıtları (*exception traces*) buradan incelenebilir. Bir uygulama çöktüğünde Logcat çoğunlukla hata mesajı ve ilgili kod satırlarına ulaşmayı sağlayan yığın izini (*stack trace*) gösterir. [Logcat ile günlükleri görüntüleme](https://developer.android.com/studio/debug/logcat)

Örneğin Kotlin kodunda şu şekilde bir günlük çıktısı (*log message*) üretilebilir:

```kotlin
Log.d("MainActivity", "Ekran yüklendi")
```

Günlük seviyeleri (*log levels*) ve etiketler (*tags*) kullanarak uygulamanın farklı bölümlerinden gelen mesajları filtrelemek mümkündür.

## SDK Yöneticisi (SDK Manager)

Android SDK, Android uygulaması geliştirmek ve derlemek için gereken platformları ve araçları içerir. SDK Yöneticisi (*SDK Manager*) üzerinden Android SDK platformları, derleme araçları (*build tools*) ve emülatör bileşenleri görüntülenip kurulabilir veya güncellenebilir.

Projenin ihtiyaç duyduğu SDK bileşenleri kullanılan Android sürümüne ve Gradle yapılandırmasına bağlıdır. Android Studio, eksik bileşenleri fark etmenize ve yüklemenize yardımcı olur.

## Android Profiler

Android Profiler, uygulama çalışırken kaynak kullanımını incelemek için kullanılır. Seçilen profil görevine (*profiling task*) bağlı olarak işlemci kullanımı (*CPU usage*), bellek kullanımı (*memory usage*) ve iş parçacıkları (*threads*) gibi ölçümler gözlemlenebilir. Bu veriler, performans sorunlarının hangi işlemler sırasında ortaya çıktığını anlamaya yardımcı olur. [Uygulama performansını profilleme](https://developer.android.com/studio/profile)

Profiler verileri ölçüm sırasında kullanılan cihaz, Android sürümü ve çalıştırma yapılandırmasından etkilenebilir. Bu nedenle performans sonuçlarını gerçek kullanım senaryolarında da değerlendirmek gerekir.

## Araçlar Birlikte Nasıl Çalışır? (Development Workflow)

Tipik bir geliştirme akışında:

1. Kod ve arayüz Android Studio editöründe hazırlanır.
2. Gradle, proje yapılandırmasına göre uygulamayı derler.
3. Uygulama emülatöre veya fiziksel cihaza yüklenip çalıştırılır.
4. Beklenmeyen davranışlar Debugger ve Logcat ile incelenir.
5. Gerekirse Profiler ile kaynak kullanımı analiz edilir.
6. Farklı cihaz ve SDK yapılandırmaları Device Manager ve SDK Manager üzerinden yönetilir.

Android Studio bu araçları bir araya getirir; uygulamanın doğruluğunu, performansını ve farklı cihazlardaki davranışını değerlendirmek yine geliştiricinin sorumluluğundadır.

## Kaynaklar

- [Android Studio’ya genel bakış](https://developer.android.com/studio/intro)
- [Uygulamayı derleme ve çalıştırma](https://developer.android.com/studio/run)
- [Logcat ile günlükleri görüntüleme](https://developer.android.com/studio/debug/logcat)
- [Uygulama performansını profilleme](https://developer.android.com/studio/profile)
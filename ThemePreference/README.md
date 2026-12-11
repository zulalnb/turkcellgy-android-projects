# Theme Preference

Bu uygulama, Android'de `SharedPreferences` kullanarak kullanıcı tercihlerini saklamayı ve uygulama yeniden açıldığında bu tercihleri kullanmayı öğrenmek amacıyla hazırlanmıştır.

Kullanıcı, uygulama içerisinden açık veya koyu tema seçebilir. Seçilen tema cihazda saklanır ve sonraki açılışta otomatik olarak uygulanır.

## Ekran Görüntüsü

<p align="center">
  <img src="./screenshots/home.gif" alt="Açık ve koyu tema seçimi" width="300" />
</p>

## Konu: SharedPreferences

`SharedPreferences`, Android uygulamalarında küçük miktardaki verileri anahtar-değer (key-value) çiftleri olarak saklamak için kullanılan bir mekanizmadır. Uygulama kapatılıp yeniden açıldığında da kaydedilen değerler korunur.

Kullanıcı tercihleri gibi basit veriler için kullanılabilir. Örneğin tema seçimi, bildirim tercihi veya uygulamanın ilk kez açılıp açılmadığı bu şekilde saklanabilir.

`SharedPreferences` verileri uygulamaya özel bir alanda tutulur. `MODE_PRIVATE` kullanıldığında bu alana yalnızca ilgili uygulama erişebilir. Bu yöntem büyük veri kümeleri veya hassas bilgileri saklamak için uygun değildir.

> **Güncel not:** `SharedPreferences` kullanımdan kaldırılmış (`deprecated`) değildir ve mevcut uygulamalarda kullanılabilir. Ancak Android, yeni veri saklama ihtiyaçları için Jetpack DataStore’u değerlendirmeyi önerir. Bu proje, `SharedPreferences` kullanımını öğretmek amacıyla hazırlanmıştır. Yeni projelerde tercihler için [Preferences DataStore](https://developer.android.com/topic/libraries/architecture/datastore) kullanılabilir.

### SharedPreferences ile Veri Kaydetme

Bu projede `getSharedPreferences()` metodu ile uygulamaya ait bir tercih alanı alınır. Tema tercihi `theme` anahtarıyla kaydedilir.

```kotlin
fun saveTheme(theme: String) {
    val pref = getSharedPreferences(packageName, MODE_PRIVATE)
    val editor = pref.edit()

    editor.putString("theme", theme)
    editor.commit()
}
```

- `getSharedPreferences(packageName, MODE_PRIVATE)`: Uygulama adına bağlı özel tercih alanını açar.
- `edit()`: Tercih alanında değişiklik yapmak için bir düzenleyici oluşturur.
- `putString("theme", theme)`: `theme` anahtarına bir metin değeri kaydeder.
- `commit()`: Değişikliği kalıcı olarak kaydeder ve işlemin sonucunu bekler.

Bu projede açık tema `light`, koyu tema ise `dark` değeriyle temsil edilir.

### SharedPreferences ile Veri Okuma

Kaydedilen değere aynı tercih alanı ve anahtar kullanılarak erişilir.

```kotlin
val selectedTheme = getSharedPreferences(packageName, MODE_PRIVATE)
    .getString("theme", "light")
```

`getString()` metodunun ikinci parametresi varsayılan değerdir. `theme` anahtarında henüz bir değer yoksa `"light"` döndürülür. Böylece uygulama ilk açıldığında açık tema kullanılır.

### Tema Tercihini Uygulama

Uygulama açılırken kaydedilen değer okunur ve ekrana uygulanır.

```kotlin
fun applyTheme() {
    if (getSharedPreferences(packageName, MODE_PRIVATE)
            .getString("theme", "light") == "dark"
    ) {
        window.decorView.rootView.setBackgroundColor(darkColor)
    } else {
        window.decorView.rootView.setBackgroundColor(lightColor)
    }
}
```

Kullanıcı tema butonlarından birine dokunduğunda seçim önce kaydedilir, ardından `applyTheme()` çağrılarak arayüz güncellenir. Böylece tercih hem hemen ekrana yansır hem de sonraki açılışta kullanılmak üzere saklanır.

## Uygulama Akışı

1. Uygulama açıldığında `SharedPreferences` içindeki `theme` değeri okunur.
2. Kayıtlı bir değer yoksa varsayılan olarak açık tema seçilir.
3. Kullanıcı açık veya koyu tema butonuna dokunur.
4. Seçim, `theme` anahtarı altında `light` veya `dark` değeriyle kaydedilir.
5. Ekranın arka planı seçilen temaya göre güncellenir.
6. Uygulama yeniden açıldığında kaydedilen tema tekrar uygulanır.

## Kullanılan Teknolojiler

- Kotlin
- Android SDK
- Android Studio
- AndroidX AppCompat
- ConstraintLayout
- Material Components
- SharedPreferences

## Öğrenme Kazanımları

- `SharedPreferences` ile basit kullanıcı tercihlerini saklama.
- Anahtar-değer yapısıyla veri kaydetme ve okuma.
- `MODE_PRIVATE` kullanarak uygulamaya özel tercih alanı oluşturma.
- Varsayılan değer belirleme.
- Kaydedilmiş kullanıcı tercihine göre arayüzü güncelleme.

## Kaynaklar

- [`SharedPreferences` API referansı | Android Developers](https://developer.android.com/reference/android/content/SharedPreferences)
- [`SharedPreferences.Editor` API referansı | Android Developers](https://developer.android.com/reference/android/content/SharedPreferences.Editor)
- [DataStore ile veri saklama | Android Developers](https://developer.android.com/topic/libraries/architecture/datastore)
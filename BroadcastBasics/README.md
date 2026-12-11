# Broadcast Basics

Bu proje, Android uygulamalarında yayın (broadcast) göndermeyi ve `BroadcastReceiver` ile yayınları yakalamayı gösterir. Uygulamada hem sistemin gönderdiği SMS yayını dinlenir hem de uygulama içinden özel bir yayın gönderilip alınır.

Gelen yayınlar gönderen, içerik ve saat bilgisiyle ekranda gösterilir. Özel yayın örneğinde gerçek bir SMS gönderilmez; uygulama tarafından oluşturulmuş örnek bir mesaj broadcast olarak iletilir.

## Ekran Görüntüsü

<table align="center">
  <tr>
    <td align="center" width="100%">
      <img src="./screenshots/home.png" alt="Sistem SMS ve özel yayın sonuçlarının gösterildiği Broadcast Basics ekranı" width="300" />
      <br />
      <strong>Broadcast Receiver Monitörü</strong>
    </td>
  </tr>
</table>

## Broadcast Nedir?

Broadcast, Android uygulamaları veya sistem bileşenleri arasında olay bildirimi göndermek için kullanılan mesajlaşma yöntemidir. Bir yayın gönderildiğinde, o yayının action değerini dinleyen receiver’lar mesajı alabilir.

Bir broadcast çoğunlukla bir olayın gerçekleştiğini bildirir. Örneğin sistem bir SMS geldiğinde yayın gönderir; uygulama ise kendi tanımladığı bir action ile uygulama içi bir olayı duyurabilir.

## BroadcastReceiver

`BroadcastReceiver`, belirli yayınları alan ve kısa süreli bir işlem yapan Android bileşenidir. Receiver arayüz sunmaz ve ayrı bir iş parçacığı oluşturmaz. `onReceive()` içinde uzun süren veya engelleyici işler yapılmamalıdır. Uzun ya da ertelenebilir işler için uygun arka plan çalışma API’si kullanılmalıdır.

Receiver’lar iki şekilde kaydedilebilir:

- **Manifest üzerinden:** Receiver, `AndroidManifest.xml` içinde tanımlanır. Uygulama çalışmıyorken sistemin uygun yayınlar için uygulama sürecini başlatabilmesini sağlar. Ancak güncel Android sürümlerinde çoğu implicit broadcast için manifest kaydı kısıtlanmıştır; her yayın bu şekilde alınamaz.
- **Çalışma zamanında:** Receiver, `registerReceiver()` ile belirli bir uygulama bağlamı ve yaşam döngüsü boyunca kaydedilir. Artık gerekli olmadığında `unregisterReceiver()` çağrılmalıdır.

## Sistem SMS Yayını

Android, cihaza yeni bir SMS ulaştığında `android.provider.Telephony.SMS_RECEIVED` action’ı ile yayın gönderir. Bu yayını alabilmek için uygulamanın `RECEIVE_SMS` iznini manifestte tanımlaması ve kullanıcıdan çalışma zamanında alması gerekir. İzin tehlikeli ve kısıtlı bir izindir; uygulama dağıtımında ilgili platform ve mağaza politikaları da dikkate alınmalıdır.

Bu projede `SmsReceiver`, manifestte tanımlanır:

```xml
<uses-permission android:name="android.permission.RECEIVE_SMS" />

<receiver
    android:name=".SmsReceiver"
    android:enabled="true"
    android:exported="true"
    android:permission="android.permission.BROADCAST_SMS">
    <intent-filter>
        <action android:name="android.provider.Telephony.SMS_RECEIVED" />
    </intent-filter>
</receiver>
```

- `RECEIVE_SMS`: Uygulamanın SMS alındı yayınını dinleyebilmesi için gereken izindir.
- `android:exported="true"`: Sistem dışından, bu durumda Android telephony bileşeninden gelen yayının receiver’a ulaşabilmesini sağlar.
- `android:permission="android.permission.BROADCAST_SMS"`: Receiver’a yayın gönderen tarafın ilgili izne sahip olmasını şart koşar.
- `uses-feature` içindeki `android:required="false"`: Telefon donanımı olmayan cihazların da uygulamayı yükleyebilmesine izin verir.

`SmsReceiver`, gelen Intent’in action değerini doğrular ve SMS parçalarını `Telephony.Sms.Intents.getMessagesFromIntent()` ile alır. Mesaj birden fazla parçadan oluşuyorsa içerik birleştirilir; gönderen ve mesaj metni `BroadcastStore` üzerinden ekrana aktarılır.

`SMS_RECEIVED` yayını, SMS’i alındı olarak bildirmek için uygulamalara iletilir. Bu örnek varsayılan SMS uygulaması değildir; mesajı sistem SMS veritabanına yazmaz veya SMS uygulamasının görevlerini üstlenmez.

## Özel Broadcast Yayını

Uygulama, butona dokunulduğunda örnek bir doğrulama kodu üretir ve özel bir action ile broadcast gönderir:

```kotlin
val intent = Intent(CustomReceiver.ACTION_CUSTOM_BROADCAST).apply {
    setPackage(packageName)
    putExtra(CustomReceiver.EXTRA_SENDER, sender)
    putExtra(CustomReceiver.EXTRA_BODY, body)
}
sendBroadcast(intent)
```

- Action, receiver’ın hangi tür yayını dinleyeceğini belirtir.
- `setPackage(packageName)`, yayını bu uygulamanın paketine sınırlar.
- `putExtra()`, gönderen ve mesaj metni gibi ek verileri taşır.
- `sendBroadcast()`, yayını uygun receiver’a iletir.

Bu örnek özel uygulama içi mesajlaşmayı gösterir; gerçek bir SMS yollamaz.

### Çalışma Zamanında Receiver Kaydetme

`CustomReceiver`, Activity görünür olduğunda `onStart()` içinde kaydedilir ve Activity görünürlükten çıktığında `onStop()` içinde kaldırılır:

```kotlin
ContextCompat.registerReceiver(
    this,
    customReceiver,
    IntentFilter(CustomReceiver.ACTION_CUSTOM_BROADCAST),
    ContextCompat.RECEIVER_NOT_EXPORTED,
)
```

`RECEIVER_NOT_EXPORTED`, receiver’ın diğer uygulamalardan gelen yayınlara açık olmamasını sağlar. Bu receiver yalnızca uygulamanın kendi yayınını dinlediği için uygun tercihtir. Receiver `onStop()` sırasında unregister edilerek Activity yaşam döngüsüyle sınırlandırılır.

Android 14 ve üzerini hedefleyen uygulamalarda çalışma zamanında kaydedilen receiver’lar için, sistem yayını özel bir istisna değilse, `RECEIVER_EXPORTED` veya `RECEIVER_NOT_EXPORTED` bayrağı belirtilmelidir. Bayrak seçimi receiver’ın kimlerden yayın alması gerektiğine göre yapılmalıdır.

## Broadcast Sonuçlarının Arayüzde Gösterilmesi

`BroadcastStore`, sistem SMS’i ve özel broadcast sonuçlarını ayrı `StateFlow` değerlerinde tutar. `MainActivity`, bu akışları `repeatOnLifecycle(Lifecycle.State.STARTED)` ile yalnızca ekran aktifken toplar.

Mesaj geldiğinde gönderen, içerik ve saat bilgisi ilgili kartta gösterilir. İçerikteki doğrulama kodu biçimine uyan sayılar görsel olarak kalınlaştırılır.

`BroadcastStore` uygulama belleğinde çalışan bir nesnedir. Verileri kalıcı depolamaya yazmadığı için alınan son mesajlar uygulama süreci sonlandığında saklanmaz.

## Uygulama Akışı

1. Uygulama açılır ve `RECEIVE_SMS` izni kontrol edilir.
2. Kullanıcı izin verirse Android’den gelen SMS yayınları `SmsReceiver` tarafından dinlenebilir.
3. Uygulama görünür olduğunda `CustomReceiver` özel action için kaydedilir.
4. Kullanıcı örnek SMS butonuna dokununca uygulama sahte bir mesaj içeren, paket kapsamlı broadcast gönderir.
5. `CustomReceiver` action ve mesaj içeriğini doğrular.
6. `SmsReceiver` veya `CustomReceiver`, mesajı ilgili `StateFlow` alanına aktarır.
7. Ekran aktifken `MainActivity` akışları toplar ve mesaj bilgilerini arayüzde gösterir.
8. Activity durduğunda özel receiver kaydı kaldırılır.

## Kullanım Senaryoları

- **Sistem olayını dinleme:** Uygulama, izin verilen bir sistem olayını receiver üzerinden karşılar.
- **Uygulama içi olay paylaşma:** Bir bileşen özel broadcast gönderir; kayıtlı receiver olayı alır.
- **Kısa süren tepki verme:** Receiver, gelen olayı kontrol edip küçük bir güncelleme yapar.
- **Arayüzü güncelleme:** Receiver, olay bilgisini uygulama içi akışa aktarır; aktif ekran bu veriyi toplar ve gösterir.

Uzun süren işler doğrudan `onReceive()` içinde çalıştırılmamalıdır. İşin niteliğine göre WorkManager veya uygun bir foreground service kullanılmalıdır.

## Kullanılan Teknolojiler

- Kotlin
- Android SDK
- `BroadcastReceiver`
- Intent ve IntentFilter
- AndroidX Core `ContextCompat.registerReceiver`
- Kotlin Coroutines ve `StateFlow`
- View Binding
- AndroidX Lifecycle
- Material Components

## Öğrenme Kazanımları

- Broadcast ve BroadcastReceiver kavramlarını anlama.
- Manifest receiver ile çalışma zamanında kaydedilen receiver arasındaki farkı öğrenme.
- Özel action ile broadcast gönderip alma.
- Intent extras ile yayın verisi taşıma.
- Receiver’ı doğru export bayrağıyla kaydetme.
- Receiver kaydını Activity yaşam döngüsüne göre yönetme.
- SMS alındı yayınını, gerekli izni ve Android manifest tanımını tanıma.
- Gelen yayının sonuçlarını `StateFlow` ile arayüze aktarma.
- `onReceive()` içinde kısa ve hızlı işlem yapmanın önemini anlama.

## Kaynaklar

- [Android: Broadcasts genel bakış](https://developer.android.com/develop/background-work/background-tasks/broadcasts)
- [Android: Implicit broadcast kısıtlamaları](https://developer.android.com/develop/background-work/background-tasks/broadcasts/broadcast-exceptions)
- [Android: `BroadcastReceiver`](https://developer.android.com/reference/android/content/BroadcastReceiver)
- [Android: `Telephony.Sms.Intents`](https://developer.android.com/reference/android/provider/Telephony.Sms.Intents)
- [Android: `RECEIVE_SMS` izni](https://developer.android.com/reference/android/Manifest.permission#RECEIVE_SMS)
# Notification Basics

Bu proje, Android uygulamalarında **yerel bildirim oluşturmayı** ve **Firebase Cloud Messaging (FCM) ile gelen push notification mesajlarını** ele alır. Bildirim izni isteme, bildirim kanalı oluşturma, bildirime dokunulduğunda uygulama içinde ilgili ekranı açma ve gelen mesajı bildirim olarak gösterme akışlarını içerir.

## Ekran Görüntüsü

<table align="center">
  <tr>
    <td align="center" width="100%">
      <img src="./screenshots/app.gif" alt="Notification Basics uygulama akışı" width="300" />
      <br />
      <strong>Bildirim oluşturma ve bildirim detay ekranı</strong>
    </td>
  </tr>
</table>

## Bildirim Nedir?

Bildirimler, uygulama açık değilken de kullanıcıya bilgi vermenin ve bir işlem için dikkatini çekmenin yollarından biridir. Android bildirimleri sistem arayüzünde gösterir; kullanıcı bunları bildirim çekmecesinde görebilir ve dokunarak uygulamayla ilgili bir ekrana geçebilir.

Bildirimler zamanında ve ilgili bir bilgi sunduğunda yararlıdır. Gereksiz veya sık bildirimler kullanıcı deneyimini olumsuz etkileyebileceğinden, hangi olaylarda bildirim gönderileceği dikkatli belirlenmelidir.

## Yerel Bildirim ve Push Notification

**Yerel bildirim**, uygulamanın cihaz üzerinde oluşturduğu bildirimdir. Bu projede kullanıcı başlık ve mesaj alanlarını doldurup bildirim oluşturma düğmesine bastığında yerel bildirim gösterilir. Bu işlem için sunucuya mesaj gönderilmesi gerekmez.

**Push notification**, uygulama dışında bir sistemden, genellikle uygulama sunucusu üzerinden Firebase Cloud Messaging’e (FCM) gönderilen ve FCM aracılığıyla cihaza ulaştırılan mesajdır. Uygulama, aldığı mesajın içeriğini işleyebilir ve uygun durumda kullanıcıya bildirim gösterebilir. Push notification gönderimi için FCM yapılandırmasının yanı sıra mesajı gönderecek bir kaynak gerekir; bu projede bir sunucu tarafı gönderim sistemi bulunmaz.

## Bildirim Oluşturma Akışı

Projede bildirim oluşturma akışı şu adımlardan oluşur:

1. Uygulama açıldığında bildirim kanalı hazırlanır.
2. Kullanıcı başlık ve mesajı girip bildirim oluşturma düğmesine dokunur.
3. Android 13 (API 33) ve üzerindeki cihazlarda uygulama, bildirim göstermek için `POST_NOTIFICATIONS` izni ister.
4. İzin verilmişse `NotificationCompat.Builder` ile bildirim hazırlanıp gösterilir.
5. Bildirime dokunulduğunda `PendingIntent`, `NotificationActivity` ekranını açar. Bildirimin başlık ve mesaj bilgileri bu ekrana aktarılır.

İzin reddedildiğinde uygulama bildirim gösteremez. Kullanıcı daha önce izin istemini reddetmişse uygulama, sistem ayarlarından bildirim iznini yönetebilmesi için yönlendirme seçeneği sunar.

## Android Bildirim Gereksinimleri

### Bildirim izni

Android 13 (API 33) ve üzeri sürümlerde, normal bildirimler için `POST_NOTIFICATIONS` çalışma zamanı izni gerekir. İzin manifest dosyasında tanımlanmalı ve bildirim gösterilmeden önce kullanıcıdan istenmelidir. Proje, izin istemini kullanıcı bildirim oluşturmayı seçtiğinde gösterir. [Android bildirim izni](https://developer.android.com/develop/ui/compose/notifications/notification-permission)

Android 13’ten eski sürümlerde bu çalışma zamanı izni bulunmaz. Ancak kullanıcı uygulamanın bildirimlerini veya ilgili bildirim kategorisini sistem ayarlarından kapatmış olabilir.

### Bildirim kanalı

Android 8.0 (API 26) ve üzeri sürümlerde her bildirim bir kanala ait olmalıdır. Kanal; bildirimlerin önem, ses ve görünürlük gibi davranışlarını gruplar ve kullanıcıya bu tercihleri sistem ayarlarından yönetme olanağı verir. Kanal oluşturulduktan sonra kullanıcı kanal ayarları üzerinde kontrol sahibidir. [Android bildirim kanalları](https://developer.android.com/develop/ui/compose/notifications/channels)

Bu projede yerel ve FCM ile alınan bildirimler `NotificationHelper` içindeki `notification_basics_high_channel` kanalını kullanır.

### Bildirime dokunma davranışı

Bildirim oluşturulurken bir `PendingIntent` tanımlanır. Kullanıcı bildirime dokunduğunda bu intent, uygulamanın `NotificationActivity` ekranını açar ve bildirim içeriğini ekrana taşır. `FLAG_IMMUTABLE` ve `FLAG_UPDATE_CURRENT` bayrakları, `PendingIntent` davranışını Android’in güncel güvenlik beklentilerine uygun şekilde tanımlar.

## Firebase Cloud Messaging

FCM, uygulamanın sunucu tarafıyla cihaz arasında push mesajlarının iletilmesini sağlar. Android uygulamasında mesajları karşılamak için `FirebaseMessagingService` sınıfından türeyen bir servis kullanılır. Bu projedeki `NotificationService`, `onMessageReceived()` metodunda gelen mesajın başlık ve metin alanlarını okur; kullanılabilir içerik varsa `NotificationHelper` üzerinden bildirim gösterir.

FCM mesajları uygulamanın açık veya arka planda olmasına ve mesajın türüne göre farklı ele alınabilir. Örneğin, klasik FCM akışında uygulama arka plandayken bildirim içeren mesajlar genellikle sistem tepsisinde doğrudan gösterilir; yalnızca veri içeren mesajlar servis tarafından işlenebilir. Bu nedenle `onMessageReceived()` her mesaj türünde ve uygulama durumunda aynı şekilde çağrılmaz. [FCM mesajlarını alma](https://firebase.google.com/docs/cloud-messaging/android/receive-messages)

Projede FCM için varsayılan bildirim simgesi ve kanal kimliği manifest meta-data alanlarında tanımlanmıştır. Böylece FCM SDK’sının sistem tarafından gösterdiği bildirimlerde de varsayılan değerler kullanılabilir.

> Bu projede FCM mesajlarını **karşılama ve işleme** örneği yer alır. Uygulama token’ını ekranda gösterme, sunucuya kaydetme veya sunucu üzerinden push gönderme akışları projeye dahil değildir.

## Proje Yapısı

| Dosya | Açıklama |
| --- | --- |
| `MainActivity.kt` | Bildirim içeriğini alma, izin akışını yönetme ve yerel bildirim oluşturma işlemlerini yürütür. |
| `NotificationHelper.kt` | Bildirim kanalını oluşturur, bildirimleri hazırlar ve gösterir. |
| `NotificationService.kt` | FCM’den gelen mesajları karşılar ve uygun içeriği bildirim olarak gösterir. |
| `NotificationActivity.kt` | Bildirime dokunulduğunda açılır ve bildirim içeriğini gösterir. |
| `AndroidManifest.xml` | Bildirim iznini, FCM servisini, varsayılan bildirim simgesini ve kanal kimliğini tanımlar. |

## Kullanılan Teknolojiler

- Kotlin
- Android SDK
- AndroidX Core `NotificationCompat`
- Firebase Cloud Messaging
- Android bildirim kanalları ve çalışma zamanı izinleri

## Kurulum

Projeyi Android Studio’da açıp çalıştırabilirsiniz. FCM ile mesaj alabilmek için projeyi Firebase’de bir Android uygulaması olarak kaydetmek, Firebase’in sağladığı `google-services.json` dosyasını `app/` modülüne eklemek ve Cloud Messaging yapılandırmasını tamamlamak gerekir. Firebase Android kurulum adımları için [FCM Android kurulum kılavuzuna](https://firebase.google.com/docs/cloud-messaging/android/get-started) bakabilirsiniz.

Yerel bildirim oluşturma akışını denemek için uygulamayı çalıştırıp başlık ve mesaj alanlarını doldurun, ardından bildirim oluşturma düğmesine dokunun. Android 13 ve üzeri cihazlarda bildirim iznini verin.

## Öğrenilen Konular

- Yerel bildirim oluşturma ve gösterme
- Bildirim iznini Android sürümüne göre yönetme
- Android bildirim kanalı oluşturma
- `NotificationCompat` ve `PendingIntent` kullanımı
- Bildirime dokunulduğunda uygulama ekranı açma
- FCM servisinde gelen mesaj içeriğini işleme
- Yerel bildirim ile push notification arasındaki fark

## Kaynaklar

- [Android bildirimler](https://developer.android.com/develop/ui/views/notifications)
- [Android bildirim izni](https://developer.android.com/develop/ui/compose/notifications/notification-permission)
- [Android bildirim kanalları](https://developer.android.com/develop/ui/compose/notifications/channels)
- [Firebase Cloud Messaging: Android kurulumu](https://firebase.google.com/docs/cloud-messaging/android/get-started)
- [Firebase Cloud Messaging: Android’de mesajları alma](https://firebase.google.com/docs/cloud-messaging/android/receive-messages)
# Service Basics

Bu proje, Android'de bir Activity'nin bir servise nasıl bağlandığını ve `Binder` aracılığıyla servis içindeki bir metoda nasıl eriştiğini göstermek amacıyla hazırlanmıştır.

`MainActivity`, `onStart()` sırasında `ExampleService` servisine bağlanır. Bağlantı kurulduğunda servis `getNumber()` metodunu çağırır ve dönen değer ekranda gösterilir. Activity `onStop()` durumuna geçtiğinde servis bağlantısını kaldırır.

## Konu: Service

`Service`, kullanıcı arayüzü sunmayan bir Android uygulama bileşenidir. Başka bir uygulama bileşeni tarafından başlatılabilir veya ona bağlanılabilir.

Service, kendi başına ayrı bir iş parçacığı oluşturmaz; uygulamanın ana iş parçacığında çalışır. Bu nedenle uzun süren veya engelleyici işlemler servisin içinde doğrudan yapılmamalı, uygun bir arka plan iş parçacığına taşınmalıdır. Ayrıca Android'de her arka plan işi için Service kullanmak gerekmez. Ertelenebilir veya koşullara bağlı işler için çoğu durumda WorkManager; kullanıcı tarafından fark edilmesi gereken devam eden işler için foreground service değerlendirilir.

## Service Türleri

Android'de servis kullanımını temel olarak başlatılmış (started) ve bağlı (bound) çalışma biçimleriyle düşünebiliriz. Bu iki biçim birbirini dışlamaz; bir Service hem başlatılmış hem de bağlı olabilir.

### Başlatılmış Service

Başlatılmış servis, `startService()` veya güncel foreground-service senaryolarında `startForegroundService()` ile başlatılır. Başlatma isteği `onStartCommand()` metoduna ulaşır. Servis, başlatma çağrısı tamamlandıktan sonra da çalışmaya devam edebilir; durması için `stopSelf()` veya `stopService()` çağrılması gerekir.

Başlatma çağrısı sonrasında Activity servisin metodlarına doğrudan erişim kazanmaz. Servisle ek iletişim gerekiyorsa ayrıca bir bağlantı arayüzü veya başka bir mesajlaşma yöntemi tasarlanmalıdır.

Başlatılmış servis, uygulama arka plana alındığında sınırsız biçimde çalışacağı garantisi vermez. Android'in arka plan çalışma ve foreground service başlatma kısıtlamaları geçerlidir. Kullanıcı tarafından fark edilmesi gereken devamlı bir işlem yapılıyorsa uygun bildirimle foreground service kullanılmalıdır.

### Bağlı Service

Bağlı servis, istemci bileşenlere bir `IBinder` arayüzü sunar. İstemci `bindService()` ile bağlanır; bağlantı kurulduğunda `ServiceConnection.onServiceConnected()` içinde Binder nesnesini alır ve servisin sunduğu işlevleri kullanabilir.

Servis yalnızca bağlantı üzerinden kullanılıyorsa son istemci bağlantıyı kaldırdığında sistem servisi yok edebilir. Ancak servis aynı zamanda `startService()` ile başlatılmışsa, tüm istemciler ayrıldıktan sonra da çalışır; bu durumda ayrıca durdurulması gerekir.

## Service Yaşam Döngüsü

Her iki kullanım biçiminde de Service nesnesi oluşturulurken `onCreate()` çağrılır ve Service sona ererken `onDestroy()` çağrılabilir. Aradaki callback'ler servis türüne ve bağlantı akışına bağlıdır.

## Service Yaşam Döngüsü Diyagramı

<p align="center">
  <img src="./screenshots/service-lifecycle.png" alt="Başlatılmış ve bağlı servislerin yaşam döngüsü" width="600" />
  <br />
  <strong>Başlatılmış ve bağlı servislerin yaşam döngüsü</strong>
</p>

Diyagram, başlatılmış ve bağlı servislerin temel yaşam döngüsü farklarını gösterir. Başlatılmış servis akışında güncel callback adı `onStartCommand()`'dır; diyagramdaki `onStart()` eski gösterimdir. Bağlı servis son istemci bağlantısını kaldırınca yok edilir; `onUnbind()` true döndürürse sonraki bağlantıda `onRebind()` çağrılır.

### Başlatılmış servis akışı

1. `startService()` servisi başlatır.
2. Service ilk kez oluşturuluyorsa `onCreate()` çağrılır.
3. `onStartCommand()` başlatma isteğini alır.
4. Servis, `stopSelf()` veya `stopService()` ile durduruluncaya kadar başlatılmış durumda kalır.
5. Servis artık kullanılmadığında `onDestroy()` çağrılır.

`onStartCommand()` tamamlanması, servisin durduğu anlamına gelmez. Başlatılmış servis için `onStop()` callback'i yoktur.

### Bağlı servis akışı

1. İstemci `bindService()` çağırır.
2. Service ilk kez oluşturuluyorsa `onCreate()` çağrılır.
3. Sistem, istemciye Binder arayüzünü vermek için `onBind()` çağırır.
4. İstemci `onServiceConnected()` callback'inde Binder'ı alır ve servisle etkileşir.
5. İstemci `unbindService()` çağırdığında servis `onUnbind()` callback'ini alır.
6. Servis yalnızca bağlı çalışıyorsa son istemci ayrıldıktan sonra yok edilebilir.

`onUnbind()` true döndürürse, son bağlantı kaldırıldıktan sonra yeni bir istemci tekrar bağlandığında `onRebind()` çağrılabilir. `onRebind()` her yeniden bağlantıda otomatik çağrılmaz; davranış önceki `onUnbind()` sonucuna bağlıdır.

## Kullanım Senaryoları

- **Activity ile servis arasında doğrudan iletişim:** Activity, bound service’e bağlanıp servis metotlarını çağırır. Bu projede `MainActivity`, `getNumber()` metodunu kullanır.
- **Activity görünürken çalışan servis:** Activity `onStart()` içinde servise bağlanır, `onStop()` içinde bağlantıyı kaldırır. Servis yalnızca Activity ekrandayken gerektiğinde uygundur.
- **Müzik oynatıcı kontrolü:** Activity, bound service üzerinden oynatmayı başlatabilir, duraklatabilir veya mevcut oynatma bilgisini alabilir. Kullanıcı uygulamadan ayrıldığında oynatmanın sürmesi gerekiyorsa servis ayrıca başlatılmış veya foreground service olarak tasarlanmalıdır.
- **Uygulama içi ortak işlem:** Birden fazla ekrandan erişilmesi gereken, aynı süreçte çalışan bir servis işlevi Binder üzerinden sunulabilir.
- **Kullanıcıya görünür uzun süreli işlem:** Navigasyon veya aktif antrenman takibi gibi kullanıcı işlem sürerken haberdar olmalıysa foreground service ve sürekli bildirim kullanılabilir.
- **Ertelenebilir arka plan işi:** Düzenli veri eşitleme veya koşullara bağlı yükleme gibi işler için doğrudan Service yerine WorkManager tercih edilebilir.

## Projede Binder Kullanımı

`ExampleService`, `Service` sınıfından türetilmiştir. Servis `onBind()` içinde kendi `IBinder` nesnesini döndürür:

```kotlin
class ExampleService : Service() {

    private val serviceBinder: IBinder = ServiceBinder()

    override fun onBind(intent: Intent): IBinder {
        return serviceBinder
    }

    fun getNumber(): Int = 1

    inner class ServiceBinder : Binder() {
        fun getService(): ExampleService = this@ExampleService
    }
}
```

`ServiceBinder`, aynı uygulama ve süreç içindeki Activity'ye `ExampleService` örneğini verir. Activity bu örneği kullanarak `getNumber()` metodunu doğrudan çağırabilir. Bu, uygulama içi bound service kullanımı için yerel Binder yaklaşımıdır.

## Activity'nin Servise Bağlanması

`MainActivity`, `onStart()` sırasında servise bağlanır. `BIND_AUTO_CREATE`, servis henüz oluşturulmamışsa bağlantı kurulurken oluşturulmasını sağlar.

```kotlin
override fun onStart() {
    super.onStart()

    val intent = Intent(this, ExampleService::class.java)
    bindService(intent, serviceConnection, BIND_AUTO_CREATE)
}
```

Bağlantı kurulduğunda Android, Binder'ı `onServiceConnected()` metoduna iletir. Activity Binder'dan servis örneğini alır, `getNumber()` çağrısını yapar ve sonucu ekranda gösterir.

Activity görünürlükten çıktığında `onStop()` içinde bağlantı kaldırılır:

```kotlin
override fun onStop() {
    super.onStop()

    if (isBound) {
        unbindService(serviceConnection)
        isBound = false
        exampleService = null
    }
}
```

Bu eşleştirme, servisin yalnızca Activity görünürken gerekli olduğu senaryolarda bağlantı yaşam döngüsünü yönetir.

## Bu Projede Olmayan Başlatılmış Service Akışı

Bu örnek `startService()` veya `onStartCommand()` kullanmaz. Servis yalnızca `bindService()` ile başlatılır ve Activity'ye bir değer döndürür. Dolayısıyla uygulama, Activity'den bağımsız olarak uzun süre çalışan bir iş veya foreground service örneği değildir.

## Uygulama Akışı

1. `MainActivity` açılır.
2. `onStart()` içinde `ExampleService` için bir Intent hazırlanır.
3. `bindService()` servisi oluşturur veya mevcut servise bağlantı kurar.
4. `ExampleService.onBind()` Binder nesnesini döndürür.
5. `onServiceConnected()` Binder üzerinden servis örneğini alır.
6. Activity `getNumber()` çağrısını yapar ve dönen `1` değerini ekranda gösterir.
7. Activity `onStop()` durumuna geçtiğinde `unbindService()` ile bağlantı kaldırılır.

## Kullanılan Teknolojiler

- Kotlin
- Android SDK
- Android `Service`
- `Binder` ve `IBinder`
- `ServiceConnection`
- AndroidX AppCompat

## Öğrenme Kazanımları

- Android Service bileşeninin rolünü anlama.
- Başlatılmış ve bağlı servis kullanım biçimlerini ayırt etme.
- `onCreate()`, `onBind()`, `onUnbind()` ve `onDestroy()` callback'lerini tanıma.
- `Binder` ile aynı süreçteki bir servisin metotlarına erişme.
- `ServiceConnection` üzerinden bağlantı durumunu yönetme.
- Activity yaşam döngüsüyle servis bağlantısını eşleştirme.
- Service'in ayrı bir iş parçacığı oluşturmadığını ve uzun işlerin ana iş parçacığında çalıştırılmaması gerektiğini öğrenme.
- Sürekli veya ertelenebilir arka plan işleri için uygun Android API'sini seçme.

## Kaynaklar

- [Android: Services genel bakış](https://developer.android.com/develop/background-work/services)
- [Android: Bound Services](https://developer.android.com/develop/background-work/services/bound-services)
- [Android: Arka plan işleri ve uygun API'yi seçme](https://developer.android.com/develop/background-work/background-tasks)
- [Android: Foreground services](https://developer.android.com/develop/background-work/services/foreground-services)
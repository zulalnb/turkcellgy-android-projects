package com.zulalnb.servicehub

import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.view.View
import android.widget.AbsListView
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isEmpty
import androidx.core.view.isVisible
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.Query
import com.google.firebase.database.database

// Uygulama açılışında tüm hizmet veren kişilerin adı, soyadı ve hizmet konusu listelenecektir.
// Eğer kullanıcı hizmet vermek isterse giriş yapması gerekecektir.
// Ekranda giriş yap butonu bulunacaktır. Bu butona basıldığında kullanıcı giriş ekranı açılacaktır.
// Giriş eposta ve şifre ile olacaktır.
// Giriş ekranında kullanıcıdan ad, soyad ve hizmet bilgileri alınacaktır.
// Giriş yaptıktan sonra ana ekrana geri dönülecek ve giriş yap butonu kaybolacaktır.
// Uygulama açıldığında kullanıcı daha önce giriş yapmışsa otomatik giriş yapmış olacaktır.

class MainActivity : AppCompatActivity() {

    private enum class FooterState {
        IDLE,
        LOADING,
        ERROR
    }

    private data class UserRecord(
        val uid: String,
        val user: User,
        val createdAt: Long?,
    )

    private data class PageRange(
        val oldestCreatedAt: Long?,
        val oldestKey: String,
        val newestCreatedAt: Long?,
        val newestKey: String,
    )

    private lateinit var auth: FirebaseAuth
    private lateinit var usersRef: DatabaseReference

    private lateinit var lvServiceProviders: ListView
    private lateinit var tvEmptyState: TextView
    private lateinit var btnSignIn: Button
    private lateinit var btnNewUsers: MaterialButton
    private lateinit var footerLoadingContainer: View
    private lateinit var footerErrorContainer: View
    private lateinit var btnRetry: Button

    private lateinit var adapter: ServiceProviderAdapter

    private val loadedRecords = mutableListOf<UserRecord>()
    private val loadedUserIds = mutableSetOf<String>()
    private val loadedPageRanges = mutableListOf<PageRange>()

    private var hasLoadedInitialPage = false
    private var isLoading = false
    private var hasMore = true
    private var hasOldestCursor = false
    private var oldestCursorCreatedAt: Long? = null
    private var oldestCursorKey: String? = null
    private var newestCreatedAt: Long? = null
    private var newestKey: String? = null

    private var footerState = FooterState.IDLE
    private var lastFailedWasInitialLoad = false
    // Eski asenkron isteklerin yeni bir yenileme sonrası listeyi ezmesini engeller.
    private var activeRequestGeneration = 0
    private var pendingScrollToTopForOwnRegistration = false

    // onStart() anında Lifecycle.State henüz STARTED olmadığı için aktiflik durumu doğrudan takip edilir.
    private var isActivityStarted = false
    private var stoppedAtElapsedMs: Long? = null

    private var activeNewRecordsQuery: Query? = null
    private var activeNewRecordsListener: ChildEventListener? = null
    private val activePageListeners = mutableListOf<Pair<Query, ChildEventListener>>()

    private val signInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            updateAuthButton()
            btnNewUsers.isVisible = false
            pendingScrollToTopForOwnRegistration = true

            if (!hasLoadedInitialPage) {
                loadInitialPage(scrollToTop = true)
            } else {
                if (adapter.count > 0) {
                    lvServiceProviders.setSelection(0)
                }
                fetchCurrentUserRecordIfMissing()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        auth = Firebase.auth
        usersRef = Firebase.database.getReference(NODE_USERS)

        bindViews()
        setupList()
        setupListeners()

        loadInitialPage(scrollToTop = false)
    }

    override fun onStart() {
        super.onStart()
        isActivityStarted = true
        updateAuthButton()

        val stoppedAt = stoppedAtElapsedMs
        stoppedAtElapsedMs = null
        val wasLongIdle = stoppedAt != null &&
            (SystemClock.elapsedRealtime() - stoppedAt) >= STALE_IDLE_THRESHOLD_MS

        // 5+ dk arka planda kalındıysa ve kullanıcı üstteyse temiz yenile; aksi halde pagination korunarak dinlemeye devam et.
        when {
            !hasLoadedInitialPage -> {
                if (!isLoading && lastFailedWasInitialLoad) {
                    loadInitialPage(scrollToTop = false)
                }
            }
            wasLongIdle && !isScrolledPastHalfFirstItem() && !pendingScrollToTopForOwnRegistration -> {
                loadInitialPage(scrollToTop = true, force = true)
            }
            else -> {
                attachAllRealtimeListeners()
            }
        }
    }

    override fun onStop() {
        super.onStop()
        isActivityStarted = false
        stoppedAtElapsedMs = SystemClock.elapsedRealtime()
        // Ekran aktif değilken gereksiz ağ ve pil tüketimini önlemek için tüm listener'ları kapatır.
        detachAllRealtimeListeners()
    }

    private fun bindViews() {
        lvServiceProviders = findViewById(R.id.lvServiceProviders)
        tvEmptyState = findViewById(R.id.tvEmptyState)
        btnSignIn = findViewById(R.id.btnSignIn)
        btnNewUsers = findViewById(R.id.btnNewUsers)
    }

    private fun setupList() {
        val footerView = layoutInflater.inflate(
            R.layout.item_list_footer,
            lvServiceProviders,
            false
        )
        footerLoadingContainer = footerView.findViewById(R.id.footerLoadingContainer)
        footerErrorContainer = footerView.findViewById(R.id.footerErrorContainer)
        btnRetry = footerView.findViewById(R.id.btnRetry)

        lvServiceProviders.setFooterDividersEnabled(false)
        lvServiceProviders.addFooterView(footerView, null, false)

        adapter = ServiceProviderAdapter(this)
        lvServiceProviders.adapter = adapter

        lvServiceProviders.setOnScrollListener(
            object : AbsListView.OnScrollListener {
                override fun onScrollStateChanged(view: AbsListView?, scrollState: Int) {
                    if (scrollState == AbsListView.OnScrollListener.SCROLL_STATE_TOUCH_SCROLL) {
                        pendingScrollToTopForOwnRegistration = false
                    }
                }

                override fun onScroll(
                    view: AbsListView?,
                    firstVisibleItem: Int,
                    visibleItemCount: Int,
                    totalItemCount: Int
                ) {
                    if (btnNewUsers.isVisible && !isScrolledPastHalfFirstItem()) {
                        btnNewUsers.isVisible = false
                    }

                    if (adapter.count == 0) return
                    if (!isLoading && hasMore && footerState != FooterState.ERROR &&
                        firstVisibleItem + visibleItemCount >= totalItemCount - PREFETCH_THRESHOLD
                    ) {
                        loadNextPage()
                    }
                }
            }
        )
    }

    private fun setupListeners() {
        btnSignIn.setOnClickListener {
            if (auth.currentUser != null) {
                showSignOutDialog()
            } else {
                signInLauncher.launch(Intent(this, SignInActivity::class.java))
            }
        }

        btnNewUsers.setOnClickListener {
            btnNewUsers.isVisible = false
            scrollFeedToTopSmoothly()
        }

        btnRetry.setOnClickListener {
            if (lastFailedWasInitialLoad) {
                loadInitialPage(scrollToTop = false)
            } else {
                loadNextPage()
            }
        }
    }

    private fun loadInitialPage(scrollToTop: Boolean, force: Boolean = false) {
        if (isLoading && !force) return

        val requestGeneration = ++activeRequestGeneration
        btnNewUsers.isVisible = false
        isLoading = true
        lastFailedWasInitialLoad = false
        updateFooter(FooterState.LOADING)
        updateEmptyState()

        // Sonraki sayfanın varlığını tek sorguda anlamak için PAGE_SIZE + 1 kayıt çekilip ters çevrilir.
        usersRef
            .orderByChild(KEY_CREATED_AT)
            .limitToLast(PAGE_SIZE + 1)
            .get()
            .addOnSuccessListener(this) { snapshot ->
                if (requestGeneration != activeRequestGeneration || isFinishing || isDestroyed) {
                    return@addOnSuccessListener
                }

                val descendingRecords = parseRecordsDescending(snapshot)
                hasMore = descendingRecords.size > PAGE_SIZE
                val pageRecords = if (hasMore) {
                    descendingRecords.take(PAGE_SIZE)
                } else {
                    descendingRecords
                }

                loadedRecords.clear()
                loadedUserIds.clear()
                loadedPageRanges.clear()
                for (record in pageRecords) {
                    if (loadedUserIds.add(record.uid)) {
                        loadedRecords.add(record)
                    }
                }

                updateNewestAnchor(loadedRecords.firstOrNull())
                updateOldestCursor(loadedRecords.lastOrNull())
                if (loadedRecords.isNotEmpty()) {
                    val newest = loadedRecords.first()
                    val oldest = loadedRecords.last()
                    loadedPageRanges.add(
                        PageRange(
                            oldestCreatedAt = oldest.createdAt,
                            oldestKey = oldest.uid,
                            newestCreatedAt = newest.createdAt,
                            newestKey = newest.uid,
                        )
                    )
                }

                adapter.replaceAll(loadedRecords.map { it.user })
                if ((scrollToTop || pendingScrollToTopForOwnRegistration) && loadedRecords.isNotEmpty()) {
                    lvServiceProviders.setSelection(0)
                    pendingScrollToTopForOwnRegistration = false
                }

                hasLoadedInitialPage = true
                isLoading = false
                updateFooter(FooterState.IDLE)
                updateEmptyState()
                attachAllRealtimeListeners()
            }
            .addOnFailureListener(this) {
                if (requestGeneration != activeRequestGeneration || isFinishing || isDestroyed) {
                    return@addOnFailureListener
                }

                isLoading = false
                lastFailedWasInitialLoad = true
                updateFooter(FooterState.ERROR)
                updateEmptyState()
                if (hasLoadedInitialPage) {
                    attachAllRealtimeListeners()
                }
            }
    }

    private fun loadNextPage() {
        if (isLoading || !hasMore || !hasOldestCursor) return
        val key = oldestCursorKey ?: return

        val requestGeneration = activeRequestGeneration
        isLoading = true
        lastFailedWasInitialLoad = false
        updateFooter(FooterState.LOADING)

        // En eski kaydın (createdAt, uid) cursor'ından önceki daha eski sayfayı getirir.
        val orderedQuery = usersRef.orderByChild(KEY_CREATED_AT)
        val pageQuery = if (oldestCursorCreatedAt != null) {
            orderedQuery.endBefore(oldestCursorCreatedAt!!.toDouble(), key)
        } else {
            orderedQuery.endBefore(null as String?, key)
        }

        pageQuery
            .limitToLast(PAGE_SIZE + 1)
            .get()
            .addOnSuccessListener(this) { snapshot ->
                if (requestGeneration != activeRequestGeneration || isFinishing || isDestroyed) {
                    return@addOnSuccessListener
                }

                val descendingRecords = parseRecordsDescending(snapshot)
                hasMore = descendingRecords.size > PAGE_SIZE
                val pageRecords = if (hasMore) {
                    descendingRecords.take(PAGE_SIZE)
                } else {
                    descendingRecords
                }

                if (pageRecords.isNotEmpty()) {
                    updateOldestCursor(pageRecords.last())
                    val newRecords = mutableListOf<UserRecord>()
                    for (record in pageRecords) {
                        if (loadedUserIds.add(record.uid)) {
                            loadedRecords.add(record)
                            newRecords.add(record)
                        }
                    }
                    if (newRecords.isNotEmpty()) {
                        adapter.addAll(newRecords.map { it.user })
                        val newest = newRecords.first()
                        val oldest = newRecords.last()
                        val range = PageRange(
                            oldestCreatedAt = oldest.createdAt,
                            oldestKey = oldest.uid,
                            newestCreatedAt = newest.createdAt,
                            newestKey = newest.uid,
                        )
                        loadedPageRanges.add(range)
                        attachPageListener(range)
                    }
                } else {
                    hasMore = false
                }

                isLoading = false
                updateFooter(FooterState.IDLE)
                updateEmptyState()
            }
            .addOnFailureListener(this) {
                if (requestGeneration != activeRequestGeneration || isFinishing || isDestroyed) {
                    return@addOnFailureListener
                }

                isLoading = false
                lastFailedWasInitialLoad = false
                updateFooter(FooterState.ERROR)
            }
    }

    private fun attachAllRealtimeListeners() {
        if (!hasLoadedInitialPage || !isActivityStarted) return

        detachAllRealtimeListeners()
        attachNewRecordsListener()
        for (range in loadedPageRanges.take(MAX_LIVE_PAGE_LISTENERS)) {
            attachPageListener(range)
        }
    }

    // Yalnızca ekrandaki en yeni kayıttan sonra eklenen yeni kayıtları (startAfter) dinler.
    private fun attachNewRecordsListener() {
        if (!hasLoadedInitialPage || !isActivityStarted) return

        val orderedQuery = usersRef.orderByChild(KEY_CREATED_AT)
        val query = when {
            newestKey != null && newestCreatedAt != null ->
                orderedQuery.startAfter(newestCreatedAt!!.toDouble(), newestKey!!)
            newestKey != null ->
                orderedQuery.startAfter(null as String?, newestKey!!)
            else ->
                orderedQuery
        }

        val listener = object : ChildEventListener {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                if (isFinishing || isDestroyed) return
                val record = parseSingleRecord(snapshot) ?: return
                onNewRecordArrived(record)
            }

            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {
                if (isFinishing || isDestroyed) return
                val record = parseSingleRecord(snapshot) ?: return
                onRecordChanged(record)
            }

            override fun onChildRemoved(snapshot: DataSnapshot) {
                if (isFinishing || isDestroyed) return
                val uid = snapshot.key ?: return
                onRecordRemoved(uid)
            }

            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) = Unit
            override fun onCancelled(error: DatabaseError) = Unit
        }

        query.addChildEventListener(listener)
        activeNewRecordsQuery = query
        activeNewRecordsListener = listener
    }

    // Eski verileri tekrar indirmemek için her yüklenen sayfayı kendi sabit aralığında (startAt..endAt) dinler.
    private fun attachPageListener(range: PageRange) {
        if (!hasLoadedInitialPage || !isActivityStarted) return
        if (activePageListeners.size >= MAX_LIVE_PAGE_LISTENERS) return

        val query = buildPageRangeQuery(range)
        val listener = object : ChildEventListener {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                if (isFinishing || isDestroyed) return
                val record = parseSingleRecord(snapshot) ?: return
                if (record.uid in loadedUserIds) {
                    onRecordChanged(record)
                } else {
                    onNewRecordArrived(record)
                }
            }

            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {
                if (isFinishing || isDestroyed) return
                val record = parseSingleRecord(snapshot) ?: return
                onRecordChanged(record)
            }

            override fun onChildRemoved(snapshot: DataSnapshot) {
                if (isFinishing || isDestroyed) return
                val uid = snapshot.key ?: return
                onRecordRemoved(uid)
            }

            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) = Unit
            override fun onCancelled(error: DatabaseError) = Unit
        }

        query.addChildEventListener(listener)
        activePageListeners.add(query to listener)
    }

    private fun buildPageRangeQuery(range: PageRange): Query {
        val orderedQuery = usersRef.orderByChild(KEY_CREATED_AT)
        val withStart = if (range.oldestCreatedAt != null) {
            orderedQuery.startAt(range.oldestCreatedAt.toDouble(), range.oldestKey)
        } else {
            orderedQuery.startAt(null as String?, range.oldestKey)
        }
        return if (range.newestCreatedAt != null) {
            withStart.endAt(range.newestCreatedAt.toDouble(), range.newestKey)
        } else {
            withStart.endAt(null as String?, range.newestKey)
        }
    }

    private fun detachAllRealtimeListeners() {
        val newRecordsQuery = activeNewRecordsQuery
        val newRecordsListener = activeNewRecordsListener
        if (newRecordsQuery != null && newRecordsListener != null) {
            newRecordsQuery.removeEventListener(newRecordsListener)
        }
        activeNewRecordsQuery = null
        activeNewRecordsListener = null

        for ((query, listener) in activePageListeners) {
            query.removeEventListener(listener)
        }
        activePageListeners.clear()
    }

    private fun fetchCurrentUserRecordIfMissing() {
        val currentUid = auth.currentUser?.uid ?: return
        if (currentUid in loadedUserIds) {
            pendingScrollToTopForOwnRegistration = false
            return
        }

        usersRef.child(currentUid)
            .get()
            .addOnSuccessListener(this) { snapshot ->
                if (isFinishing || isDestroyed) return@addOnSuccessListener
                val record = parseSingleRecord(snapshot) ?: return@addOnSuccessListener
                onNewRecordArrived(record)
            }
    }

    private fun onNewRecordArrived(record: UserRecord) {
        if (!loadedUserIds.add(record.uid)) return

        val wasScrolledDown = isScrolledPastHalfFirstItem()
        val firstVisiblePos = lvServiceProviders.firstVisiblePosition
        val firstChildTop = lvServiceProviders.getChildAt(0)?.top ?: 0
        val topOffset = firstChildTop - lvServiceProviders.paddingTop

        val insertIndex = findInsertIndex(record)
        loadedRecords.add(insertIndex, record)

        if (insertIndex == 0) {
            updateNewestAnchor(record)
            expandTopPageRangeWith(record)
        }
        if (loadedRecords.size == 1) {
            updateOldestCursor(record)
            hasMore = false
        }

        adapter.insertAt(insertIndex, record.user)
        updateEmptyState()

        val isOwnRecord = record.uid == auth.currentUser?.uid
        val shouldScrollToTopForSelf = isOwnRecord || pendingScrollToTopForOwnRegistration

        // Kendi kaydında direkt üste çık; başkasının kaydında aşağıdaysa scroll'u koruyup "Yeni kayıtlar" butonunu göster.
        when {
            shouldScrollToTopForSelf -> {
                if (isOwnRecord) {
                    pendingScrollToTopForOwnRegistration = false
                }
                btnNewUsers.isVisible = false
                lvServiceProviders.setSelection(0)
            }
            wasScrolledDown -> {
                if (insertIndex <= firstVisiblePos) {
                    lvServiceProviders.setSelectionFromTop(firstVisiblePos + 1, topOffset)
                }
                btnNewUsers.isVisible = true
            }
            else -> {
                lvServiceProviders.setSelection(0)
                btnNewUsers.isVisible = false
            }
        }
    }

    private fun onRecordChanged(record: UserRecord) {
        val index = loadedRecords.indexOfFirst { it.uid == record.uid }
        if (index == -1) return
        if (loadedRecords[index].user == record.user) return

        loadedRecords[index] = loadedRecords[index].copy(user = record.user)
        adapter.updateAt(index, record.user)
    }

    private fun onRecordRemoved(uid: String) {
        val removedIndex = loadedRecords.indexOfFirst { it.uid == uid }
        if (removedIndex == -1) return

        val wasScrolledDown = isScrolledPastHalfFirstItem()
        val firstVisiblePos = lvServiceProviders.firstVisiblePosition
        val firstChildTop = lvServiceProviders.getChildAt(0)?.top ?: 0
        val topOffset = firstChildTop - lvServiceProviders.paddingTop

        loadedRecords.removeAt(removedIndex)
        loadedUserIds.remove(uid)
        adapter.removeAt(removedIndex)

        // Uç kayıt silindiyse realtime/pagination sınırlarını güncel tutar.
        if (removedIndex == 0) {
            updateNewestAnchor(loadedRecords.firstOrNull())
        }
        if (removedIndex == loadedRecords.size) {
            updateOldestCursor(loadedRecords.lastOrNull())
        }

        // Görünür ilk satırın yukarısından silme olduysa ekranın zıplamasını önler.
        if (wasScrolledDown && loadedRecords.isNotEmpty() && removedIndex < firstVisiblePos) {
            val adjustedPos = (firstVisiblePos - 1).coerceAtLeast(0)
            lvServiceProviders.setSelectionFromTop(adjustedPos, topOffset)
        }

        if (btnNewUsers.isVisible && !isScrolledPastHalfFirstItem()) {
            btnNewUsers.isVisible = false
        }

        updateEmptyState()

        if (hasMore && !isLoading && footerState != FooterState.ERROR &&
            loadedRecords.size < PAGE_SIZE
        ) {
            loadNextPage()
        }
    }

    private fun expandTopPageRangeWith(record: UserRecord) {
        if (loadedPageRanges.isEmpty()) {
            loadedPageRanges.add(
                PageRange(
                    oldestCreatedAt = record.createdAt,
                    oldestKey = record.uid,
                    newestCreatedAt = record.createdAt,
                    newestKey = record.uid,
                )
            )
        } else {
            loadedPageRanges[0] = loadedPageRanges[0].copy(
                newestCreatedAt = record.createdAt,
                newestKey = record.uid,
            )
        }
    }

    private fun findInsertIndex(record: UserRecord): Int {
        val index = loadedRecords.indexOfFirst { existing ->
            compareDescending(record, existing) < 0
        }
        return if (index == -1) loadedRecords.size else index
    }

    private fun compareDescending(first: UserRecord, second: UserRecord): Int {
        val firstTime = first.createdAt ?: Long.MIN_VALUE
        val secondTime = second.createdAt ?: Long.MIN_VALUE
        return if (firstTime != secondTime) {
            secondTime.compareTo(firstTime)
        } else {
            second.uid.compareTo(first.uid)
        }
    }

    private fun parseRecordsDescending(snapshot: DataSnapshot): List<UserRecord> {
        val ascending = mutableListOf<UserRecord>()
        for (child in snapshot.children) {
            val record = parseSingleRecord(child) ?: continue
            ascending.add(record)
        }
        return ascending.asReversed()
    }

    private fun parseSingleRecord(snapshot: DataSnapshot): UserRecord? {
        val uid = snapshot.key ?: return null
        val user = snapshot.getValue(User::class.java) ?: return null
        val createdAt = snapshot.child(KEY_CREATED_AT).getValue(Long::class.java)
        return UserRecord(uid = uid, user = user, createdAt = createdAt)
    }

    private fun updateNewestAnchor(newestRecord: UserRecord?) {
        newestCreatedAt = newestRecord?.createdAt
        newestKey = newestRecord?.uid
    }

    private fun updateOldestCursor(oldestRecord: UserRecord?) {
        if (oldestRecord != null) {
            oldestCursorCreatedAt = oldestRecord.createdAt
            oldestCursorKey = oldestRecord.uid
            hasOldestCursor = true
        } else {
            oldestCursorCreatedAt = null
            oldestCursorKey = null
            hasOldestCursor = false
        }
    }

    // İlk satırın yarısından fazlası ekran dışına çıktıysa kullanıcı aşağı kaydırmış sayılır.
    private fun isScrolledPastHalfFirstItem(): Boolean {
        if (adapter.count == 0 || lvServiceProviders.isEmpty()) return false
        if (lvServiceProviders.firstVisiblePosition > 0) return true
        val firstChild = lvServiceProviders.getChildAt(0) ?: return false
        val hiddenTopPx = lvServiceProviders.paddingTop - firstChild.top
        return hiddenTopPx > firstChild.height / 2
    }

    // Çok aşağıdan dönüşte uzun animasyonu önlemek için önce eşik pozisyona atlayıp sonra yumuşak kaydırır.
    private fun scrollFeedToTopSmoothly() {
        if (adapter.count == 0) return
        if (lvServiceProviders.firstVisiblePosition > SMOOTH_SCROLL_JUMP_THRESHOLD) {
            lvServiceProviders.setSelection(SMOOTH_SCROLL_JUMP_THRESHOLD)
        }
        lvServiceProviders.smoothScrollToPosition(0)
    }

    private fun updateFooter(state: FooterState) {
        footerState = state
        footerLoadingContainer.isVisible = state == FooterState.LOADING
        footerErrorContainer.isVisible = state == FooterState.ERROR
    }

    private fun updateEmptyState() {
        tvEmptyState.isVisible = hasLoadedInitialPage &&
            !isLoading &&
            footerState != FooterState.ERROR &&
            adapter.count == 0
    }

    private fun updateAuthButton() {
        val isSignedIn = auth.currentUser != null
        btnSignIn.setText(if (isSignedIn) R.string.action_sign_out else R.string.action_sign_in)
    }

    private fun showSignOutDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_sign_out_title)
            .setMessage(R.string.dialog_sign_out_message)
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.action_sign_out) { _, _ ->
                auth.signOut()
                updateAuthButton()
                Toast.makeText(this, R.string.message_signed_out, Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    companion object {
        private const val PAGE_SIZE = 15
        private const val PREFETCH_THRESHOLD = 2
        private const val SMOOTH_SCROLL_JUMP_THRESHOLD = 15
        private const val MAX_LIVE_PAGE_LISTENERS = 10
        private const val STALE_IDLE_THRESHOLD_MS = 5 * 60 * 1000L
        private const val NODE_USERS = "users"
        private const val KEY_CREATED_AT = "createdAt"
    }
}
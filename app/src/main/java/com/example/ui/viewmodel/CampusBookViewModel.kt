package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.toUserFriendlyFirestoreMessage
import com.example.data.model.CampusFriendship
import com.example.data.model.CampusNotification
import com.example.data.model.CampusStory
import com.example.data.model.ChatUserProfile
import com.example.data.model.CollegePost
import com.example.data.model.UserProfile
import com.example.data.repository.FirestoreCampusBookRepository
import com.example.data.repository.FirestoreRepository
import com.example.data.repository.addCollegePostComment
import com.example.data.repository.createCollegePost
import com.example.data.repository.incrementCollegePostShare
import com.example.data.repository.setCollegePostReaction
import com.example.data.repository.updateCollegePost
import com.example.data.repository.voteCollegePostPoll
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CampusBookViewModel(
    private val firestoreRepo: FirestoreRepository,
    private val campusRepo: FirestoreCampusBookRepository,
    val currentUserId: String
) : ViewModel() {

    companion object {
        private const val TAG = "CampusBookViewModel"
        private const val STOP_TIMEOUT_MS = 5000L
    }

    val stories: StateFlow<List<CampusStory>> = campusRepo.observeStories()
        .catch { err ->
            if (err is CancellationException) throw err
            Log.w(TAG, "observeStories error", err)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val friendships: StateFlow<List<CampusFriendship>> = campusRepo.observeMyFriendships(currentUserId)
        .catch { err ->
            if (err is CancellationException) throw err
            Log.w(TAG, "observeMyFriendships error", err)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val notifications: StateFlow<List<CampusNotification>> = campusRepo.observeMyNotifications(currentUserId)
        .catch { err ->
            if (err is CancellationException) throw err
            Log.w(TAG, "observeMyNotifications error", err)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val unreadNotificationCount: StateFlow<Int> = notifications
        .map { list -> list.count { !it.isRead } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 0)

    private val _isSubmittingStory = MutableStateFlow(false)
    val isSubmittingStory: StateFlow<Boolean> = _isSubmittingStory.asStateFlow()

    private val _isSubmittingPost = MutableStateFlow(false)
    val isSubmittingPost: StateFlow<Boolean> = _isSubmittingPost.asStateFlow()

    private val _campusToast = MutableStateFlow<String?>(null)
    val campusToast: StateFlow<String?> = _campusToast.asStateFlow()

    fun clearToast() {
        _campusToast.value = null
    }

    fun createStory(
        profile: UserProfile?,
        text: String,
        imageUrl: String,
        bgStyle: String,
        onSuccess: () -> Unit = {}
    ) {
        if (_isSubmittingStory.value) return
        viewModelScope.launch {
            _isSubmittingStory.value = true
            campusRepo.createStory(profile, text, imageUrl, bgStyle)
                .onSuccess {
                    _campusToast.value = "আপনার স্টোরি প্রকাশিত হয়েছে!"
                    onSuccess()
                }
                .onFailure { err ->
                    _campusToast.value = err.toUserFriendlyFirestoreMessage("স্টোরি প্রকাশ করা যায়নি।")
                }
            _isSubmittingStory.value = false
        }
    }

    fun markStoryViewed(storyId: String) {
        viewModelScope.launch {
            campusRepo.markStoryViewed(storyId)
        }
    }

    fun deleteStory(storyId: String) {
        viewModelScope.launch {
            campusRepo.deleteStory(storyId)
                .onSuccess { _campusToast.value = "স্টোরি মুছে ফেলা হয়েছে।" }
                .onFailure { err -> _campusToast.value = err.toUserFriendlyFirestoreMessage("স্টোরি মোছা যায়নি।") }
        }
    }

    fun createSocialPost(
        profile: UserProfile?,
        category: String,
        text: String,
        imageUrl: String,
        bgStyle: String,
        feeling: String,
        pollOptions: List<String> = emptyList(),
        hashtags: List<String> = emptyList(),
        onSuccess: () -> Unit = {}
    ) {
        if (_isSubmittingPost.value) return
        viewModelScope.launch {
            _isSubmittingPost.value = true
            firestoreRepo.createCollegePost(
                profile = profile,
                category = category,
                text = text,
                imageUrl = imageUrl,
                bgStyle = bgStyle,
                feeling = feeling,
                pollOptions = pollOptions,
                hashtags = hashtags
            ).onSuccess {
                _campusToast.value = if (pollOptions.size >= 2) {
                    "ক্যাম্পাস পোলে আপনার ভোটগ্রহণ শুরু হয়েছে!"
                } else {
                    "ক্যাম্পাসবুকে আপনার পোস্ট প্রকাশিত হয়েছে!"
                }
                onSuccess()
            }.onFailure { err ->
                _campusToast.value = err.toUserFriendlyFirestoreMessage("পোস্ট প্রকাশ করা যায়নি।")
            }
            _isSubmittingPost.value = false
        }
    }

    fun editSocialPost(
        postId: String,
        category: String,
        text: String,
        bgStyle: String,
        feeling: String,
        hashtags: List<String> = emptyList(),
        onSuccess: () -> Unit = {}
    ) {
        if (_isSubmittingPost.value) return
        viewModelScope.launch {
            _isSubmittingPost.value = true
            firestoreRepo.updateCollegePost(
                postId = postId,
                category = category,
                text = text,
                bgStyle = bgStyle,
                feeling = feeling,
                hashtags = hashtags
            ).onSuccess {
                _campusToast.value = "পোস্ট আপডেট করা হয়েছে!"
                onSuccess()
            }.onFailure { err ->
                _campusToast.value = err.toUserFriendlyFirestoreMessage("পোস্ট আপডেট করা যায়নি।")
            }
            _isSubmittingPost.value = false
        }
    }

    fun voteOnPoll(post: CollegePost, optionIndex: Int) {
        viewModelScope.launch {
            firestoreRepo.voteCollegePostPoll(post.id, optionIndex)
                .onSuccess {
                    _campusToast.value = "আপনার ভোট গৃহীত হয়েছে!"
                }
                .onFailure { err ->
                    _campusToast.value = err.toUserFriendlyFirestoreMessage("ভোট দেওয়া যায়নি।")
                }
        }
    }

    fun reactToPost(post: CollegePost, emoji: String, myProfile: UserProfile?) {
        val currentEmoji = post.myReaction(currentUserId)
        val same = currentEmoji == emoji
        viewModelScope.launch {
            firestoreRepo.setCollegePostReaction(post.id, emoji, same)
                .onSuccess {
                    if (!same && post.authorId.isNotBlank() && post.authorId != currentUserId) {
                        val actor = myProfile?.displayName?.takeIf { it.isNotBlank() } ?: "একজন সহপাঠী"
                        campusRepo.createNotification(
                            recipientUid = post.authorId,
                            actorProfile = myProfile,
                            type = "reaction",
                            targetId = post.id,
                            message = "$actor আপনার পোস্টে $emoji রিঅ্যাক্ট করেছেন।"
                        )
                    }
                }
                .onFailure { err ->
                    _campusToast.value = err.toUserFriendlyFirestoreMessage("রিঅ্যাকশন আপডেট করা যায়নি।")
                }
        }
    }

    fun addSocialComment(
        post: CollegePost,
        myProfile: UserProfile?,
        text: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            firestoreRepo.addCollegePostComment(post.id, myProfile, text)
                .onSuccess {
                    if (post.authorId.isNotBlank() && post.authorId != currentUserId) {
                        val actor = myProfile?.displayName?.takeIf { it.isNotBlank() } ?: "একজন সহপাঠী"
                        campusRepo.createNotification(
                            recipientUid = post.authorId,
                            actorProfile = myProfile,
                            type = "comment",
                            targetId = post.id,
                            message = "$actor আপনার পোস্টে মন্তব্য করেছেন: \"${text.trim().take(60)}\""
                        )
                    }
                    onSuccess()
                }
                .onFailure { err ->
                    _campusToast.value = err.toUserFriendlyFirestoreMessage("মন্তব্য যোগ করা যায়নি।")
                }
        }
    }

    fun recordPostShare(postId: String) {
        viewModelScope.launch {
            firestoreRepo.incrementCollegePostShare(postId)
        }
    }

    fun sendFriendRequest(myProfile: UserProfile?, target: ChatUserProfile) {
        viewModelScope.launch {
            campusRepo.sendFriendRequest(myProfile, target)
                .onSuccess { _campusToast.value = "${target.displayName}-কে ফ্রেন্ড রিকোয়েস্ট পাঠানো হয়েছে।" }
                .onFailure { err -> _campusToast.value = err.toUserFriendlyFirestoreMessage("ফ্রেন্ড রিকোয়েস্ট পাঠানো যায়নি।") }
        }
    }

    fun acceptFriendRequest(friendship: CampusFriendship, myProfile: UserProfile?) {
        viewModelScope.launch {
            campusRepo.acceptFriendRequest(friendship, myProfile)
                .onSuccess { _campusToast.value = "ফ্রেন্ড রিকোয়েস্ট গ্রহণ করা হয়েছে!" }
                .onFailure { err -> _campusToast.value = err.toUserFriendlyFirestoreMessage("রিকোয়েস্ট গ্রহণ করা যায়নি।") }
        }
    }

    fun removeFriendship(pairId: String, removedMessage: String = "তালিকা থেকে সরানো হয়েছে।") {
        viewModelScope.launch {
            campusRepo.removeFriendship(pairId)
                .onSuccess { _campusToast.value = removedMessage }
                .onFailure { err -> _campusToast.value = err.toUserFriendlyFirestoreMessage("সম্পন্ন করা যায়নি।") }
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            campusRepo.markNotificationRead(notificationId)
        }
    }

    fun markAllNotificationsRead() {
        val unreadIds = notifications.value.filter { !it.isRead }.map { it.id }
        if (unreadIds.isEmpty()) return
        viewModelScope.launch {
            campusRepo.markAllNotificationsRead(unreadIds)
        }
    }
}

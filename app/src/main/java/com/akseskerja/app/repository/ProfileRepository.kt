package com.akseskerja.app.repository

import com.akseskerja.app.data.LocalStore
import com.akseskerja.app.data.UserProfile

class ProfileRepository(private val store: LocalStore) {

    fun profile(): UserProfile = store.profile()

    fun save(profile: UserProfile) {
        store.saveProfile(profile)
    }

    fun isLoggedIn(): Boolean = store.loggedIn

    fun logout() = store.logout()

    fun applicationCount(): Int = ApplicationRepository(store).total()

    fun bookmarkCount(): Int = store.bookmarks().size
}

package com.example.vulnmemo.data.prefs

import android.content.Context
import android.content.SharedPreferences

/**
 * 로그인 세션 및 앱 설정 값을 관리하는 클래스.
 *
 * [의도된 취약점: Insecure Local Storage]
 * SharePreferences는 기본적으로 평문 XML 파일로 저장된다. 이 클래스는
 * EncryptedSharedPreferences 등 암호화 계층을 전혀 적용하지 않았으므로,
 * 루팅된 기기나 에뮬레이터에서 다음 경로를 열어보면 값이 그대로 노출된다.
 *     /data/data/com.example.vulnmemo/shared_prefs/vulnmemo_prefs.xml
 */
class SessionManager (context: Context) {
	private val prefs: SharedPreferences =
		context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

	fun login(userId: String, token: String) {
		prefs.edit()
			.putString(KEY_USER_ID, userId)
			.putString(KEY_AUTH_TOKEN, token)	// 평문 저장 (의도된 취약점)
			.putBoolean(KEY_IS_LOGGED_IN, true)
			.apply()
	}

	fun logout() {
		prefs.edit()
			.remove(KEY_USER_ID)
			.remove(KEY_AUTH_TOKEN)
			.putBoolean(KEY_IS_LOGGED_IN, false)
			.apply()
	}

	fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)

	fun getUserId(): String? = prefs.getString(KEY_USER_ID, null)

	fun getAuthToken(): String? = prefs.getString(KEY_AUTH_TOKEN, null)

	fun setServerUrl(url: String) {
		prefs.edit().putString(KEY_SERVER_URL, url).apply()
	}

	fun getServerUrl(): String = prefs.getString(KEY_SERVER_URL, DEFAULT_SERVER_URL) ?: DEFAULT_SERVER_URL

	companion object {
		private const val PREF_NAME = "vulnmemo_prefs"
		private const val KEY_USER_ID = "user_id"
		private const val KEY_AUTH_TOKEN = "auth_token"
		private const val KEY_IS_LOGGED_IN = "is_logged_in"
		private const val KEY_SERVER_URL = "server_url"
		private const val DEFAULT_SERVER_URL = "https://test-server.example.com"
	}

}
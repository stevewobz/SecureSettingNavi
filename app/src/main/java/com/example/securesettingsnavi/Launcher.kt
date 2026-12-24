package com.example.securesettingsnavi

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings

/** 設定画面を開いた結果 */
enum class OpenResult {
    /** 指定した画面が開けた */
    OPENED,

    /** 指定した画面は開けず、設定アプリのトップを開いた */
    FELL_BACK_TO_SETTINGS,

    /** 設定アプリ自体も開けなかった（通常は起きない） */
    FAILED,
}

/**
 * 設定画面を開く係。
 * 上から順に試して、開けなかったら次を試し、全部ダメなら設定アプリのトップを開きます。
 * 「開けない画面を押したらアプリが落ちる」ということが起きないようにしています。
 */
object Launcher {

    fun open(context: Context, targets: List<Target>, packageName: String? = null): OpenResult {
        for (target in targets) {
            if (tryStart(context, buildIntent(target, packageName))) return OpenResult.OPENED
        }
        return if (tryStart(context, Intent(Settings.ACTION_SETTINGS))) {
            OpenResult.FELL_BACK_TO_SETTINGS
        } else {
            OpenResult.FAILED
        }
    }

    /** 設定アプリが「開いた画面の中で光らせる行」を受け取るときの名前（設定アプリ側で決まっている） */
    private const val EXTRA_FRAGMENT_ARGS = ":settings:show_fragment_args"
    private const val EXTRA_FRAGMENT_ARG_KEY = ":settings:fragment_args_key"

    private fun buildIntent(target: Target, packageName: String?): Intent {
        val intent = Intent(target.action)
        if (target.forPackage && packageName != null) {
            intent.data = Uri.fromParts("package", packageName, null)
        }
        target.settingsPackage?.let { intent.setPackage(it) }
        target.highlightKey?.let { key ->
            // 設定アプリはこの中の「行の名前」を見て、その行までスクロールし色を付けます。
            // 受け取れない端末では無視されるだけで、害はありません。
            intent.putExtra(EXTRA_FRAGMENT_ARGS, Bundle().apply { putString(EXTRA_FRAGMENT_ARG_KEY, key) })
            intent.putExtra(EXTRA_FRAGMENT_ARG_KEY, key)
        }
        return intent
    }

    private fun tryStart(context: Context, intent: Intent): Boolean {
        return try {
            context.startActivity(intent)
            true
        } catch (e: ActivityNotFoundException) {
            false
        } catch (e: SecurityException) {
            // 権限が必要な画面（普通のアプリからは開けない画面）の場合
            false
        }
    }
}

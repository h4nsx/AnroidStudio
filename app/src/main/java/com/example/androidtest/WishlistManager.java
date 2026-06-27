package com.example.androidtest;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.HashSet;
import java.util.Set;

public class WishlistManager {
    private static final String PREF_NAME = "wishlist_prefs";
    private static final String KEY_WISHLIST = "wishlist_items";

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static Set<String> getWishlist(Context context) {
        return getPrefs(context).getStringSet(KEY_WISHLIST, new HashSet<>());
    }

    public static void addToWishlist(Context context, String productId) {
        Set<String> list = new HashSet<>(getWishlist(context));
        list.add(productId);
        getPrefs(context).edit().putStringSet(KEY_WISHLIST, list).apply();
    }

    public static void removeFromWishlist(Context context, String productId) {
        Set<String> list = new HashSet<>(getWishlist(context));
        list.remove(productId);
        getPrefs(context).edit().putStringSet(KEY_WISHLIST, list).apply();
    }

    public static boolean isInWishlist(Context context, String productId) {
        return getWishlist(context).contains(productId);
    }
}

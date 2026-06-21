package com.example.healthcareapp;

import android.content.Context;
import com.bumptech.glide.annotation.GlideModule;
import com.bumptech.glide.module.AppGlideModule;
import com.bumptech.glide.GlideBuilder;
import com.bumptech.glide.load.engine.cache.LruResourceCache;

@GlideModule
public class MyAppGlideModule extends AppGlideModule {
    @Override
    public void applyOptions(Context context, GlideBuilder builder) {
        // Customize Glide's memory cache size (for example, 10 MB)
        int memoryCacheSizeBytes = 10 * 1024 * 1024; // 10 MB
        builder.setMemoryCache(new LruResourceCache(memoryCacheSizeBytes));
    }
}

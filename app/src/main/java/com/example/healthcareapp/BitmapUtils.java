package com.example.healthcareapp;

import android.graphics.Bitmap;
import java.io.ByteArrayOutputStream;

public class BitmapUtils {


    public static Bitmap byteArrayToBitmap(byte[] byteArray) {
        return android.graphics.BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length);
    }
}

/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */
package com.raite.crcc.systemui.provider

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DisplayDBHelper(context: Context?) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(SQL_CREATE_DATA_TABLE)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS " + DisplayContract.ItemEntry.TABLE_NAME)
        onCreate(db)
    }

    companion object {
        private const val DATABASE_NAME = "systemui_db.db"
        private const val DATABASE_VERSION = 1

        private val SQL_CREATE_DATA_TABLE =
            ("CREATE TABLE " + DisplayContract.ItemEntry.TABLE_NAME + " ("
                    + DisplayContract.ItemEntry.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + DisplayContract.ItemEntry.COLUMN_DISPLAY_ID + " INTEGER NOT NULL,"
                    + DisplayContract.ItemEntry.COLUMN_DISPLAY_TYPE + " INTEGER DEFAULT 0 );")
    }
}
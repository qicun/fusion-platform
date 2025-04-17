/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */
package com.raite.crcc.systemui.provider

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import android.view.Display
import com.raite.crcc.systemui.config.DisplayType
import com.raite.crcc.systemui.config.ScreenConfig
import com.raite.crcc.systemui.utils.Plog


class DisplayContentProvider : ContentProvider() {
    private val TAG = "DisplayContentProvider"
    private lateinit var mOpenHelper: DisplayDBHelper

    override fun onCreate(): Boolean {
        Plog.i(TAG, "onCreate")
        mOpenHelper = DisplayDBHelper(context)
        if (!hasDefaultValues()) {
            //放入两个屏的默认值
            insertDefaultValues()
        }
        return true
    }

    private fun hasDefaultValues(): Boolean {
        val db: SQLiteDatabase = mOpenHelper.readableDatabase
        val cursor = db.query(
            DisplayContract.ItemEntry.TABLE_NAME, null, null, null, null, null, null
        )
        val hasValues = cursor.count > 0
        cursor.close()
        Plog.i(TAG, "hasDefaultValues $hasValues")
        return hasValues
    }

    private fun insertDefaultValues() {
        Plog.i(TAG, "insertDefaultValues")
        val db = mOpenHelper.writableDatabase
        val defaultDisplay = ContentValues().apply {
            put(DisplayContract.ItemEntry.COLUMN_DISPLAY_ID, Display.DEFAULT_DISPLAY)
            put(DisplayContract.ItemEntry.COLUMN_DISPLAY_TYPE, DisplayType.DISPLAY_TYPE_NONE)
        }
        db.insert(DisplayContract.ItemEntry.TABLE_NAME, null, defaultDisplay)

        val secondDisplay = ContentValues().apply {
            put(DisplayContract.ItemEntry.COLUMN_DISPLAY_ID, ScreenConfig.SECOND_DISPLAY_ID)
            put(DisplayContract.ItemEntry.COLUMN_DISPLAY_TYPE, DisplayType.DISPLAY_TYPE_NONE)
        }
        db.insert(DisplayContract.ItemEntry.TABLE_NAME, null, secondDisplay)
    }

    override fun query(
        uri: Uri,
        projection: Array<String>?,
        selection: String?,
        selectionArgs: Array<String>?,
        sortOrder: String?
    ): Cursor? {
        Plog.i(TAG, "query")
        val database = mOpenHelper.readableDatabase
        val cursor: Cursor
        val match = sUriMatcher.match(uri)
        when (match) {
            ITEMS -> {
                cursor = database.query(
                    DisplayContract.ItemEntry.TABLE_NAME, projection, selection, selectionArgs,
                    null, null, sortOrder
                )
            }

            ITEM_ID -> {
                val newSelection = DisplayContract.ItemEntry.COLUMN_ID + "=?"
                val newSelectionArgs = arrayOf(ContentUris.parseId(uri).toString())
                cursor = database.query(
                    DisplayContract.ItemEntry.TABLE_NAME, projection, newSelection,
                    newSelectionArgs, null, null, sortOrder
                )
            }

            else -> throw IllegalArgumentException("Cannot query unknown URI $uri")
        }

        cursor.setNotificationUri(context?.contentResolver, uri)
        return cursor
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        Plog.i(TAG, "insert")
        val match = sUriMatcher.match(uri)
        return when (match) {
            ITEMS -> insertItem(uri, values)
            else -> throw IllegalArgumentException("Insertion is not supported for $uri")
        }
    }

    private fun insertItem(uri: Uri, values: ContentValues?): Uri? {
        val value = values?.getAsString(DisplayContract.ItemEntry.COLUMN_DISPLAY_ID)
        requireNotNull(value) { "Int value is required" }

        val database = mOpenHelper.writableDatabase
        val id = database.insert(DisplayContract.ItemEntry.TABLE_NAME, null, values)
        if (id == -1L) {
            return null
        }

        context?.contentResolver?.notifyChange(uri, null)
        return ContentUris.withAppendedId(DisplayContract.ItemEntry.CONTENT_URI, id)
    }

    override fun update(
         uri: Uri,
         values: ContentValues?,
         selection: String?,
         selectionArgs: Array<out String>?
     ): Int {
        Plog.i(TAG, "update")
         val match = sUriMatcher.match(uri)
         return when (match) {
             ITEMS -> updateItem(uri, values, selection, selectionArgs)
             ITEM_ID -> {
                 val newSelection = DisplayContract.ItemEntry.COLUMN_ID + "=?"
                 val newSelectionArgs = arrayOf(ContentUris.parseId(uri).toString())
                 updateItem(uri, values, newSelection, newSelectionArgs)
             }

             else -> throw IllegalArgumentException("Update is not supported for $uri")
         }
     }

    private fun updateItem(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {
        if (values?.size() == 0) {
            return 0
        }

        val database = mOpenHelper.writableDatabase
        val rowsUpdated =
            database.update(DisplayContract.ItemEntry.TABLE_NAME, values, selection, selectionArgs)
        if (rowsUpdated != 0) {
            context?.contentResolver?.notifyChange(uri, null)
        }
        return rowsUpdated
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?): Int {
        throw UnsupportedOperationException()
    }

    override fun getType(uri: Uri): String? {
        Plog.i(TAG, "getType")
        val match = sUriMatcher.match(uri)
        return when (sUriMatcher.match(uri)) {
            ITEMS ->
                "vnd.android.cursor.dir/" + DisplayContract.AUTHORITY +
                        "/" + DisplayContract.PATH_DATA
            ITEM_ID ->
                "vnd.android.cursor.item/" + DisplayContract.AUTHORITY +
                        "/" + DisplayContract.PATH_DATA
            else -> throw IllegalStateException("Unknown URI $uri with match $match")
        }
    }

    companion object {
        private const val ITEMS = 100
        private const val ITEM_ID = 101

        private val sUriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(DisplayContract.AUTHORITY, DisplayContract.PATH_DATA, ITEMS)
            addURI(DisplayContract.AUTHORITY, DisplayContract.PATH_DATA + "/#", ITEM_ID)
        }
    }
}
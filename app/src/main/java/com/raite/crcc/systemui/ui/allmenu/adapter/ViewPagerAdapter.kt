/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.ui.allmenu.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.raite.crcc.systemui.R

class ViewPagerAdapter(
    private val mContext: Context, dataList: ArrayList<ArrayList<Any>>,
    private var clickListener: AppItemEventCallback?,
    private var isEdit: Boolean = false
) :
    RecyclerView.Adapter<ViewHolder>() {

    private val TAG = "ViewPagerAdapter"

    private var mDataList: ArrayList<ArrayList<Any>> = dataList
    private var mAdapterList: ArrayList<AppGridAdapter> = ArrayList()


    // 创建列表项的视图持有者
    override fun onCreateViewHolder(vg: ViewGroup, viewType: Int): ViewHolder {
        // 根据布局文件item_mobile.xml生成视图对象
        val v: View =
            LayoutInflater.from(mContext).inflate(R.layout.item_app_list_container, vg, false)
        return ItemHolder(v)
    }

    override fun getItemCount(): Int {
        return mDataList.size
    }

    // 绑定列表项的视图持有者
    override fun onBindViewHolder(vh: ViewHolder, position: Int) {
        val holder = vh as ItemHolder
        val allAppAdapter =
            AppGridAdapter(mContext, mDataList.get(position), clickListener, isEdit)
        mAdapterList.add(allAppAdapter)

        val recyclerview = holder.recyclerView
        recyclerview.adapter = allAppAdapter

        val layoutManager = GridLayoutManager(mContext, 7).apply {
            spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                override fun getSpanSize(position: Int): Int {
                    return 1
                }
            }
        }

        recyclerview.layoutManager = layoutManager
    }

    // 定义列表项的视图持有者
    inner class ItemHolder(v: View) : ViewHolder(v) {
        var recyclerView: RecyclerView = v.findViewById(R.id.rv_all_app_tab)
    }

    fun updateEditState(mode: Boolean) {
        isEdit = mode
    }
}

/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.ui.allmenu.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.chad.library.adapter.base.BaseMultiItemAdapter
import com.raite.crcc.systemui.App
import com.raite.crcc.systemui.databinding.ItemAppBinding
import com.raite.crcc.systemui.ui.allmenu.model.AppInfo
import com.raite.crcc.systemui.utils.AllMenuHelper
import com.raite.crcc.systemui.ui.allmenu.adapter.AppItemEventCallback

class AppGridAdapter(
    val mContext: Context,
    val datas: List<Any>,
    val clickListener: AppItemEventCallback?,
    var isEditMode: Boolean
) : BaseMultiItemAdapter<Any>(datas) {
    class CarAppVH(val binding: ItemAppBinding) : RecyclerView.ViewHolder(binding.root)

    private val inflater: LayoutInflater = LayoutInflater.from(mContext)

    init {
        addItemType(0, object : OnMultiItemAdapterListener<Any, CarAppVH> {
            override fun onBind(holder: CarAppVH, position: Int, item: Any?) {
                (item as AppInfo).also {
                    val drawable = AllMenuHelper.getDrawable(
                        App.mContext, it
                    )
                    holder.binding.ivAppIcon.setImageDrawable(drawable)
                    holder.binding.tvAppName.text = it.name
                }
                holder.binding.itemLayout.setOnClickListener { view ->
                    clickListener?.onAppClickEvent(item)
                }
            }

            override fun onCreate(context: Context, parent: ViewGroup, viewType: Int): CarAppVH {
                return CarAppVH(ItemAppBinding.inflate(inflater, parent, false))
            }
        }).onItemViewType { _, _ -> 0 }
    }
}
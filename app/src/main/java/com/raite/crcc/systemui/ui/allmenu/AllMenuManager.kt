/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.ui.allmenu

import android.app.Dialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.Point
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.children
import androidx.lifecycle.Observer
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.raite.crcc.systemui.R
import com.raite.crcc.systemui.config.ScreenConfig
import com.raite.crcc.systemui.ui.allmenu.model.AllMenuRepository
import com.raite.crcc.systemui.ui.allmenu.adapter.AppItemEventCallback
import com.raite.crcc.systemui.ui.allmenu.adapter.ViewPagerAdapter
import com.raite.crcc.systemui.ui.allmenu.model.AppInfo
import com.raite.crcc.systemui.utils.AllMenuHelper
import com.raite.crcc.systemui.utils.Plog
import com.raite.crcc.systemui.utils.UiUtil.setRaiteBackgroundColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AllMenuManager(context: Context, mParentView: View) {

    private var mContext: Context? = context
    private var mViewPagerAdapter: ViewPagerAdapter? = null
    private lateinit var mAppClickListener: AppItemEventCallback
    private var mAllAppList: MutableList<AppInfo> = mutableListOf()
    private val mViewPagerList: ArrayList<ArrayList<Any>> = ArrayList()
    private lateinit var mDialog: Dialog
    private lateinit var mPopupView: View
    private lateinit var mViewPager2: ViewPager2
    private lateinit var mTabLayout: TabLayout
    private lateinit var mLayoutEditmode: LinearLayout
    private lateinit var mConfirmButton: Button
    private lateinit var mCancelButton: Button
    private lateinit var mSelectTextView: TextView
    private var mDismissListener: PopWindowDismissListener? = null
    private val mPageSize = 14
    private var mCarLinkPageIndex = -1
    private var mRecentUseCount = 0
    private var isAllMenuEditMode = false

    private val mReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            Plog.i(TAG, "onReceive:${intent?.action} ${intent?.dataString}")
            AllMenuRepository.loadAppListAsync()
        }
    }

    private val mAppListChangeObserver: Observer<MutableList<AppInfo>> =
        Observer<MutableList<AppInfo>> { t ->
            Plog.i(TAG, " mAppListChangeObserver updateAppData()")
            updateAppData(t)
        }

    companion object {
        private val TAG = "AllMenuManager"
    }

    init {
        mContext = context
        Plog.i(TAG, "onInit()")
        initPopUpWindow()
        AllMenuRepository.mAppListLiveData.observeForever(mAppListChangeObserver)
        registerReceiver()
    }

    private fun registerReceiver() {
        val filter = IntentFilter()
        filter.addAction(Intent.ACTION_PACKAGE_ADDED)
        filter.addAction(Intent.ACTION_PACKAGE_REMOVED)
        filter.addDataScheme("package")
        mContext?.registerReceiver(mReceiver, filter)
    }

    fun showPopUpWindow(editMode: Boolean) {
        Plog.i(TAG, "showPopUpWindow!")
        if (mAllAppList.isEmpty()) {
            Plog.e(TAG, "need get app list again, if it's empty!")
            getAppData()
        }
        setEditMode(editMode)
        if (!mDialog.isShowing) {
            mDialog.show()
        }
    }

    fun dismissPopupWindow() {
        Plog.i(TAG, "dismissPopupWindow !")
        if (mDialog.isShowing) {
            mDialog.dismiss()
        }
    }

    fun release() {
        dismissPopupWindow()
        AllMenuRepository.mAppListLiveData.removeObserver(mAppListChangeObserver)
        mContext = null
        mViewPagerAdapter = null
    }

    private fun setEditMode(editMode: Boolean) {
        if (isAllMenuEditMode != editMode) {
            isAllMenuEditMode = editMode
            handleAllData()
            if (isAllMenuEditMode) {
                getRecentUseData()
                mLayoutEditmode.visibility = View.VISIBLE
                mTabLayout.visibility = View.GONE
            } else {
                initTab()
                mTabLayout.visibility = View.VISIBLE
                mLayoutEditmode.visibility = View.GONE
            }
            mViewPagerAdapter!!.updateEditState(isAllMenuEditMode)
            mViewPagerAdapter!!.notifyDataSetChanged()
        }
    }

    private fun initPopUpWindow() {
        mPopupView = LayoutInflater.from(mContext).inflate(R.layout.layout_allmenu, null, false)
        initView()

        mDialog = Dialog(mContext!!, R.style.AllMenuStyle)
        mDialog.setContentView(mPopupView)
        mDialog.setCanceledOnTouchOutside(true)
        mDialog.setCancelable(true)

        val params = mDialog.window?.attributes
        params?.title = "AllMenu"
        params?.width = ViewGroup.LayoutParams.MATCH_PARENT
        params?.height = getScreenHeight(mContext!!) - ScreenConfig.NAVIGATION_BAR_HEIGHT
        mDialog.window?.attributes = params
        mDialog.window?.setDimAmount(0f)
        mDialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN)
        mDialog.window?.setType(WindowManager.LayoutParams.TYPE_SYSTEM_DIALOG)
        mDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        mDialog.window?.setWindowAnimations(R.style.pupDialog)
        mDialog.setOnDismissListener { mDismissListener?.onDismiss() }
    }

    private fun getScreenHeight(context: Context): Int {
        val wm = context.getSystemService(WindowManager::class.java)
        val point = Point()
        wm.defaultDisplay.getRealSize(point)
        return point.y
    }

    private fun initView() {
        mAppClickListener = object : AppItemEventCallback {
            override fun onAppClickEvent(appInfo: Any) {
                handleItemClick(appInfo)
            }
        }

        initViewPager()
        initTabLayout()
        initEditView()
    }

    private fun initEditView() {
        mLayoutEditmode = mPopupView.findViewById(R.id.layout_editmode)
        mConfirmButton = mPopupView.findViewById(R.id.confirm_button)
        mCancelButton = mPopupView.findViewById(R.id.cancel_button)
        mSelectTextView = mPopupView.findViewById(R.id.tv_select_number)

        mConfirmButton.setOnClickListener {
            getRecentUseData()
            mDialog.dismiss()
        }

        mCancelButton.setOnClickListener {
            if (isAllMenuEditMode) {
                getAppData()
            }
            mDialog.dismiss()
        }

        if (isAllMenuEditMode) {
            getRecentUseData()
            mLayoutEditmode.visibility = View.VISIBLE
        } else {
            mLayoutEditmode.visibility = View.GONE
        }
    }

    private fun initViewPager() {
        // 构建适配器
        mViewPagerAdapter = ViewPagerAdapter(
            mContext!!, mViewPagerList, mAppClickListener, isAllMenuEditMode
        )

        mViewPager2 = mPopupView.findViewById<ViewPager2>(R.id.vp_all_menu)
        // 设置翻页视图的排列方向为水平方向
        mViewPager2.orientation = ViewPager2.ORIENTATION_HORIZONTAL
        // 为翻页视图添加适配器
        mViewPager2.adapter = mViewPagerAdapter

        mViewPager2.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {

            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                Plog.i(TAG, "onPageSelected position:$position")
                val index = mTabLayout.selectedTabPosition
                if (position >= mCarLinkPageIndex) {
                    Plog.i(TAG, "onPageSelected index:$index")
                    if (index != 1) {
                        mTabLayout.selectTab(mTabLayout.getTabAt(1))
                    }
                } else {
                    if (index != 0) {
                        mTabLayout.selectTab(mTabLayout.getTabAt(0))
                    }
                }
            }
        })

    }

    private fun initTab() {
        mTabLayout.removeAllTabs()
        mTabLayout.newTab().setText(mContext?.getString(R.string.str_allmenu_tab_all_app))
            .let { mTabLayout.addTab(it) }
    }

    private fun initTabLayout() {
        mTabLayout = mPopupView.findViewById(R.id.all_menu_tab)
        if (!isAllMenuEditMode) {
            mTabLayout.visibility = View.VISIBLE
        } else {
            mTabLayout.visibility = View.GONE
        }

        initTab()

        mTabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                tab?.view?.children?.let {
                    for (childView in it) {
                        if (childView is TextView) {
                            childView.setTextAppearance(R.style.RaiteText_tab_select)
                            Plog.i(TAG, "onTabSelected childView" + childView.text)
                            break
                        }
                    }
                }
                val pageIndex = mViewPager2.currentItem
                if (tab?.position == 0) {//车机应用
                    if (pageIndex >= mCarLinkPageIndex) {
                        mViewPager2.setCurrentItem(0, true)
                    }
                } else {
                    if (pageIndex < mCarLinkPageIndex) {
                        mViewPager2.setCurrentItem(mCarLinkPageIndex, true)
                    }
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {
                tab?.view?.children?.let {
                    for (childView in it) {
                        if (childView is TextView) {
                            Plog.i(TAG, "onTabUnselected childView" + childView.text)
                            childView.setTextAppearance(R.style.RaiteText_tab_unselect)
                            break
                        }
                    }
                }
            }

            override fun onTabReselected(tab: TabLayout.Tab?) = Unit
        })
    }

    private fun initCarLinkPageIndex() {
        mCarLinkPageIndex = -1
        mAllAppList.let {
            val size = it.size
            val last = size % mPageSize
            var pageCount = size / mPageSize
            if (last != 0) {
                pageCount++
            }

            mCarLinkPageIndex = pageCount
        }

        Plog.i(TAG, "mCarLinkPageIndex() $mCarLinkPageIndex")
    }

    private fun getAppData() {
        Plog.i(TAG, "getAppData()")
        GlobalScope.launch(Dispatchers.IO) {
            AllMenuRepository.refreshAllApp().let {
                mAllAppList = it.toMutableList()
                Plog.i(TAG, "getAppData ()mAllAppList:" + mAllAppList.size)
                handleAllData()
            }

            withContext(Dispatchers.Main) {
                Plog.i(TAG, "notifyDataSetChanged()")
                mViewPagerAdapter?.notifyDataSetChanged()
            }
        }
    }

    private fun updateAppData(it: MutableList<AppInfo>) {
        if (it.size > 0) {
            mAllAppList = it.toMutableList()
            Plog.i(TAG, "getAppData ()mAllAppList:" + mAllAppList.size)
            handleAllData()
            Plog.i(TAG, "notifyDataSetChanged()")
            mViewPagerAdapter?.notifyDataSetChanged()
        }
    }

    private fun handleAllData() {
        synchronized(Companion::class.java) {
            mViewPagerList.clear()
            handleData(mAllAppList)
        }
    }

    private fun handleData(appList: List<Any>?) {
        Plog.i(TAG, "handleData ():" + appList?.size)

        appList?.let {
            val size = it.size
            val last = size % mPageSize
            var pageCount = size / mPageSize
            if (last != 0) {
                pageCount++
            }
            Plog.i(TAG, "pageCount $pageCount ")
            var tmpList: ArrayList<Any>
            for (i in 0 until pageCount) {
                tmpList = ArrayList()
                if (i == pageCount - 1) {
                    val lastIndex = appList.size - (mPageSize * i)
                    for (j in 0 until lastIndex) {
                        val appInfo = appList[mPageSize * i + j]
                        tmpList.add(appInfo)
                    }
                    mViewPagerList.add(tmpList)
                } else {
                    for (j in 0 until mPageSize) {
                        val appInfo = appList[mPageSize * i + j]
                        tmpList.add(appInfo)
                    }
                    mViewPagerList.add(tmpList)
                }
            }
        }
    }

    private fun handleItemClick(appInfo: Any) {
        if (appInfo is AppInfo) {
            Plog.i(
                TAG, "handleItemClick ${appInfo.name}"
            )
            if (!isAllMenuEditMode) {
                AllMenuHelper.startApp(mContext!!, appInfo)
                mDialog.dismiss()
            } else {
                if (appInfo.isRecentUse) {
                    appInfo.isRecentUse = false
                    mRecentUseCount--
                    Plog.i(TAG, "mRecentUseCount:$mRecentUseCount")
                } else {
                    if (mRecentUseCount >= 4) {
                        return
                    }
                    appInfo.isRecentUse = true
                    mRecentUseCount++
                    Plog.i(TAG, "mRecentUseCount:$mRecentUseCount")
                }
                mViewPagerAdapter?.notifyDataSetChanged()
                updateSelectText()
            }
        }
    }

    private fun updateSelectText() {
        mSelectTextView.text =
            mContext?.getString(R.string.str_recentuse_front) + mRecentUseCount + mContext?.getString(
                R.string.str_recentuse_end
            )
    }

    private fun getRecentUseData(): List<AppInfo> {
        var appList: MutableList<AppInfo> = mutableListOf()
        GlobalScope.launch(Dispatchers.IO) {
            appList =
                AllMenuRepository.refreshAllApp().filter { appInfo: AppInfo -> appInfo.isRecentUse }
                    .toMutableList()
            appList.forEach { appInfo ->
                Plog.i(TAG, "getRecentUseData:" + appInfo.name)
            }
            mRecentUseCount = appList.size
            Plog.i(TAG, "init  mRecentUseCount:$mRecentUseCount")
            withContext(Dispatchers.Main) {
                updateSelectText()
            }
        }
        return appList
    }

    private fun updateData() {
        GlobalScope.launch(Dispatchers.IO) {
            handleAllData()

            withContext(Dispatchers.Main) {
                if (!isAllMenuEditMode) {
                    initTab()
                }
                mViewPagerAdapter?.notifyDataSetChanged()
            }
        }
    }

    fun setDismissListener(listener: PopWindowDismissListener) {
        mDismissListener = listener
    }

    fun onConfigurationChanged() {
        mContext?.let {
            mPopupView.setRaiteBackgroundColor(it, R.color.color_0b1018)
            mTabLayout.setTabTextColors(
                it.getColor(R.color.color_565A64),
                it.getColor(R.color.white)
            )
            AllMenuRepository.mAppListLiveData.value?.let { it1 -> updateAppData(it1) }
        }
    }

    interface PopWindowDismissListener {
        fun onDismiss()
    }

}
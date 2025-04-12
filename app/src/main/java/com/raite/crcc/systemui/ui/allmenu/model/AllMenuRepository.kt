/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.ui.allmenu.model

import android.app.usage.UsageStats
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import com.raite.crcc.systemui.App
import com.raite.crcc.systemui.R
import com.raite.crcc.systemui.utils.Plog
import com.raite.crcc.systemui.utils.SingleLiveData
import com.raite.crcc.systemui.utils.ThreadPoolManager
import java.util.Collections
import java.util.stream.Collectors

object AllMenuRepository {

    const val TAG = "AllMenuRepository"

    private val packageManager: PackageManager by lazy {
        App.mContext.packageManager
    }

    private val usageStateManager: UsageStatsManager =
        App.mContext.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

    /**
     * app使用状态map，按照包名键入
     */
    private var mUsageStateMap: Map<String, UsageStats>? = null

    /**
     * app列表
     */
    private var mAppList: MutableList<AppInfo> = mutableListOf()

    var mAppListLiveData: SingleLiveData<MutableList<AppInfo>> = SingleLiveData()

    /**
     * 默认APP初始化顺序
     * key：包名
     * value：[AppInfo.sortIndex]
     */
    private val mDefaultAppOrderMap = HashMap<String, Int>()

    /**
     * APP黑名单（通过包名过滤）
     */
    private val mAppBlacklist = mutableSetOf<String>()

    /**
     * app数据库操作对象
     */
    private val mExecutor = ThreadPoolManager.getSingleThreadPool()

    init {
        //加载默认app顺序
        val defaultAppArray =
            App.mContext.resources.getStringArray(R.array.default_application_pkg_list)
        for (i in defaultAppArray.indices) {
            mDefaultAppOrderMap[defaultAppArray[i]] = i
        }
        //添加app黑名单
        App.mContext.resources.getStringArray(R.array.app_blacklist).forEach {
            mAppBlacklist.add(it)
        }
    }

    suspend fun refreshAllApp(): List<AppInfo> {
        Plog.i(TAG, "refreshAllApp mAppList.size=${mAppList.size}")
        mAppList.clear()
        mAppList.addAll(getAllApps())
        mAppListLiveData.postValue(mAppList)
        return mAppList
    }

    /**
     * 异步加载app列表
     */
    fun loadAppListAsync() {
        Plog.i(TAG, "loadAppListAsync mAppList.size=${mAppList.size}")
        mExecutor.execute {
            mAppList.clear()
            mAppList.addAll(getAllApps())
            mAppListLiveData.postValue(mAppList)
        }
    }

    /**
     * 获取安装的app
     */
    private fun getInstalledApps(): List<ResolveInfo> {
        val intent = Intent().apply {
            action = Intent.ACTION_MAIN
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val list =
            packageManager.queryIntentActivities(intent, 0).filter { it.activityInfo != null }
        Plog.i(TAG, "getInstalledApps total:${list.size}")
        Collections.sort(list, CompareTime())
        return list
    }

    /**
     * 按安装时间进行排序
     */
    class CompareTime : Comparator<ResolveInfo> {
        override fun compare(o1: ResolveInfo, o2: ResolveInfo): Int {
            val len1 =
                packageManager.getPackageInfo(o1.activityInfo.packageName, 0).firstInstallTime
            val len2 =
                packageManager.getPackageInfo(o2.activityInfo.packageName, 0).firstInstallTime
            return (len1 - len2).toInt()
        }
    }

    private fun resolveInfo2AppInfo(ri: ResolveInfo) = AppInfo().apply {
        packageName = ri.activityInfo.packageName
        activity = ri.activityInfo.name
        name = ri.loadLabel(packageManager).toString()
        iconResource = ri.iconResource
    }

    /**
     * 从PackageManager中获取已安装的应用列表
     * @return 返回列表——不包含黑名单应用
     */
    private fun getAllApps(): List<AppInfo> {
        Plog.i(TAG, "getAllApps")
        val list = processAppList(getInstalledApps().stream().map { resolveInfo2AppInfo(it) }
            .collect(Collectors.toList())).apply {
            Plog.v(TAG, "--------getAllApps----start-----------")
            forEach {
                Plog.v(TAG, "${it.packageName}\n")
            }
            Plog.v(TAG, "--------getAllApps----end-----------")
        }
        Plog.i(TAG, "getAllApps " + list.size)
        return list
    }

    /**
     * 对从pm获取到的app列表处理：
     * 1、过滤黑名单
     * 2、按照默认顺序排序
     *
     * @param apps
     * @return
     */
    private fun processAppList(apps: List<AppInfo>): List<AppInfo> {
        Plog.i(TAG, "processAppList ():")
        return apps.stream()
            // 过滤黑名单应用
            .filter { !mAppBlacklist.contains(it.packageName) }.map { app: AppInfo ->
                // 不包含在应用列表中的app处理
                if (mDefaultAppOrderMap.containsKey(app.packageName)) {
                    app.sortIndex = mDefaultAppOrderMap[app.packageName]!!
                }
                return@map app
            }.sorted(Comparator.comparingInt(AppInfo::sortIndex)).collect(Collectors.toList())
    }

    /**
     * 从系统UsageStateManager中获取app使用usageState
     * 1.过滤黑名单应用
     * 2.过滤未使用的app
     */
    private suspend fun getRecentlyUsedApp(count: Int? = 1) : List<AppInfo> {
        val recentApps = arrayListOf<AppInfo>()
        val result = usageStateManager.queryAndAggregateUsageStats(0L, System.currentTimeMillis())
        //过滤未使用的app
        result.filter {
            it.value.lastTimeUsed != 0L && !mAppBlacklist.contains(it.key)
        }.forEach { item ->
            mAppList.forEach { appInfo ->
                if (item.key.equals(appInfo.packageName)) {
                    appInfo.lastTimeUsed = item.value.lastTimeUsed
                    recentApps.add(appInfo)
                    if(recentApps.size==count){
                        return recentApps
                    }
                }
            }
        }
        return recentApps
    }
}
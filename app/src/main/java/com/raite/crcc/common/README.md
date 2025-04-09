# 概述
com.raite.crcc.common 是在 crcc 多个子项目中共用的代码，当前没有使用 maven 管理，而是将该共用代码分别复制到每一个
 crcc 项目中

# 版本迭代流程
1. 统一在 RailCluster 项目中编辑 common 内容并维护版本记录
2. 其它 crcc 子项目是从 RailCluster 子项目的 common 内容复制
3. 其它 crcc 子项目可以临时编辑 common 内容以添加功能或修复问题，但需要最终同步到 RailCluster 项目的 common 中，并由 RailCluster 项目更新版本记录

# 版本更新记录

## 20250409-01

1. 统一定义公共代码的 pacakge 为 com.raite.crcc.common
2. 增加 PropMode，允许对 CarProp 指定信号交互方式，
   支持读、写、监听变化，flag 的形式，即：支持他们的组合。默认为同时包含读、写、监听变化
3. 各 crcc 子项目复制 common 内容后，需要修改
   com.raite.crcc.common.Constants.LOG_GROUP_TAG 的值为当前项目相关的合理内容

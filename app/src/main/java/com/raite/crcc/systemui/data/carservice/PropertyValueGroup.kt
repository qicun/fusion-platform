package com.raite.crcc.systemui.data.carservice

data class PropertyValueGroup<T>(
    val value: PropertyValue<T>? = null,
    val valueLastAvailable: PropertyValue<T>? = null,
    val remoteReadOnlyValue: PropertyValue<T>? = null,
    val remoteReadOnlyValueLastAvailable: PropertyValue<T>? = null,
)

/**
 * 在当前 PropertyValueGroup 基础上更新一个新的 value。该值可能来自主动从远端节点读取的值、远端节点通知的
 * 更新值、或者来自本地业务的手动修改。例如在回读逻辑中，会手动更新该值，再向远端节点发送值
 */
fun <T> PropertyValueGroup<T>.appendNewValue(
    newValue: PropertyValue<T>?
): PropertyValueGroup<T> {
    // 新的 valueLastAvailable 默认为上一个的 valueLastAvailable
    var valueLastAvailable: PropertyValue<T>? = this.valueLastAvailable
    if (this.value?.status?.isAvailable() == true) {
        // 当上一个的 value 状态为可用时，新的 valueLastAvailable 记录为上一个的 value
        valueLastAvailable = this.value
    }
    if (newValue?.status?.isAvailable() == true) {
        // 当 newValue 的状态为可以用的，新的 valueLastAvailable 记录为 newValue
        valueLastAvailable = newValue
    }

    val resultValue: PropertyValueGroup<T> = this.copy(
        value = newValue,
        valueLastAvailable = valueLastAvailable,
    )
    return resultValue
}

/**
 * 在当前 PropertyValueGroup 基础上更新一个新的 remoteReadOnlyValue。该值可能来自主动从远端节点读取的
 * 值、或者远端节点通知的更新值
 */
fun <T> PropertyValueGroup<T>.appendRemoteReadOnlyValue(
    newRemoteReadOnlyValue: PropertyValue<T>?
): PropertyValueGroup<T> {
    // 新的 remoteReadOnlyValueLastAvailable 默认为上一个的 remoteReadOnlyValueLastAvailable
    var remoteReadOnlyValueLastAvailable: PropertyValue<T>? = this.remoteReadOnlyValueLastAvailable
    if (this.remoteReadOnlyValue?.status?.isAvailable() == true) {
        // 当上一个的 remoteReadOnlyValue 状态为可用时，新的 remoteReadOnlyValueLastAvailable 记录为
        // 上一个的 remoteReadOnlyValue
        remoteReadOnlyValueLastAvailable = this.remoteReadOnlyValue
    }
    if (newRemoteReadOnlyValue?.status?.isAvailable() == true) {
        // 当 newRemoteReadOnlyValue 的状态为可以用的，新的 remoteReadOnlyValueLastAvailable 记录为
        // newRemoteReadOnlyValue
        remoteReadOnlyValueLastAvailable = newRemoteReadOnlyValue
    }

    val resultValue: PropertyValueGroup<T> = this.copy(
        remoteReadOnlyValue = newRemoteReadOnlyValue,
        remoteReadOnlyValueLastAvailable = remoteReadOnlyValueLastAvailable,
    )
    return resultValue
}

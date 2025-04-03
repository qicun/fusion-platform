package com.raite.crcc.systemui.data.carservice

import android.car.VehiclePropertyType

sealed class CarVehiclePropertyType private constructor() {

    data object Int32 : CarVehiclePropertyType() {
        override fun matchPropertyId(propertyId: Int): Boolean {
            return propertyId and VehiclePropertyType.MASK == VehiclePropertyType.INT32
        }
    }

    data object Int32Vec : CarVehiclePropertyType() {
        override fun matchPropertyId(propertyId: Int): Boolean {
            return propertyId and VehiclePropertyType.MASK == VehiclePropertyType.INT32_VEC
        }
    }

    data object Float : CarVehiclePropertyType() {
        override fun matchPropertyId(propertyId: Int): Boolean {
            return propertyId and VehiclePropertyType.MASK == VehiclePropertyType.FLOAT
        }
    }

    data object FloatVec : CarVehiclePropertyType() {
        override fun matchPropertyId(propertyId: Int): Boolean {
            return propertyId and VehiclePropertyType.MASK == VehiclePropertyType.FLOAT_VEC
        }
    }

    data object Bytes : CarVehiclePropertyType() {
        override fun matchPropertyId(propertyId: Int): Boolean {
            return propertyId and VehiclePropertyType.MASK == VehiclePropertyType.BYTES
        }
    }

    /**
     * 判断 propertyId 中的 VehiclePropertyType 是否与当前 CarVehiclePropertyType 匹配
     */
    abstract fun matchPropertyId(propertyId: Int): Boolean

}

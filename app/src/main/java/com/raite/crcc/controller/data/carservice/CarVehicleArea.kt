package com.raite.crcc.systemui.data.carservice

import android.car.VehicleAreaDoor
import android.car.VehicleAreaMirror
import android.car.VehicleAreaSeat
import android.car.VehicleAreaType
import android.car.VehicleAreaWindow

sealed class CarVehicleArea private constructor() {

    data object Global : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaType.VEHICLE_AREA_TYPE_GLOBAL
        }
    }

    /**
     * 主驾车门位置
     */
    data object FrontLeftDoor : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaDoor.DOOR_ROW_1_LEFT
        }
    }

    /**
     * 副驾车门位置
     */
    data object FrontRightDoor : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaDoor.DOOR_ROW_1_RIGHT
        }
    }

    /**
     * 左后车门位置
     */
    data object RearLeftDoor : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaDoor.DOOR_ROW_2_LEFT
        }
    }

    /**
     * 右后车门位置
     */
    data object RearRightDoor : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaDoor.DOOR_ROW_2_RIGHT
        }
    }

    /**
     * 尾门位置
     */
    data object TrunkDoor : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaDoor.DOOR_REAR
        }
    }

    /**
     * 左前车窗控制-车窗位置状态
     */
    data object FrontLeftWindow : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaWindow.WINDOW_ROW_1_LEFT
        }
    }

    /**
     * 右前车窗控制-车窗位置状态
     */
    data object FrontRightWindow : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaWindow.WINDOW_ROW_1_RIGHT
        }
    }

    /**
     * 左后车窗控制-车窗位置状态
     */
    data object RearLeftWindow : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaWindow.WINDOW_ROW_2_LEFT
        }
    }

    /**
     * 右后车窗控制-车窗位置状态
     */
    data object RearRightWindow : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaWindow.WINDOW_ROW_2_RIGHT
        }
    }

    /**
     * 主驾座椅位置
     */
    data object FrontLeftSeat : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaSeat.SEAT_ROW_1_LEFT
        }
    }

    /**
     * 副驾座椅位置
     */
    data object FrontRightSeat : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaSeat.SEAT_ROW_1_RIGHT
        }
    }

    /**
     * 左后座椅位置
     */
    data object RearLeftSeat : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaSeat.SEAT_ROW_2_LEFT
        }
    }

    /**
     * 右后座椅位置
     */
    data object RearRightSeat : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaSeat.SEAT_ROW_2_RIGHT
        }
    }

    /**
     * 三排左侧座椅位置
     */
    data object ThreeLeftSeat : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaSeat.SEAT_ROW_3_LEFT
        }
    }

    /**
     * 三排右侧座椅位置
     */
    data object ThreeRightSeat : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaSeat.SEAT_ROW_3_RIGHT
        }
    }

    /**
     * 单遮阳帘控制-遮阳帘位置状态
     */
    data object SingleSunshade : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaWindow.WINDOW_ROOF_TOP_1
        }
    }

    /**
     * 前雨刮-前雨刮位置状态
     */
    data object FrontWiper : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaWindow.WINDOW_FRONT_WINDSHIELD
        }
    }

    /**
     * 后雨刮-后雨刮位置状态
     */
    data object RearWiper : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaWindow.WINDOW_REAR_WINDSHIELD
        }
    }

    /**
     * 前遮阳帘-前遮阳帘位置状态
     */
    data object FrontSunshade : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaWindow.WINDOW_ROOF_TOP_1
        }
    }

    /**
     * 后遮阳帘-后遮阳帘位置状态
     */
    data object RearSunshade : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaWindow.WINDOW_ROOF_TOP_2
        }
    }

    /**
     * 方向盘-左后视镜调节状态
     */
    data object LeftAreaMirror : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaMirror.MIRROR_DRIVER_LEFT
        }
    }

    /**
     * 方向盘-右后视镜调节状态
     */
    data object RightAreaMirror : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaMirror.MIRROR_DRIVER_RIGHT
        }
    }

    abstract fun toCarPropertyAreaId(): Int

    fun matchAreaId(areaId: Int): Boolean {
        return toCarPropertyAreaId() == areaId
    }

}

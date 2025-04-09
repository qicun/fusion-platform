package com.raite.crcc.systemui.data.carservice

import android.car.VehicleAreaDoor
import android.car.VehicleAreaMirror
import android.car.VehicleAreaSeat
import android.car.VehicleAreaType
import android.car.VehicleAreaWindow

sealed class CarVehicleArea private constructor() {

    /**
     * 没有特殊的指定区域
     */
    data object Global : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaType.VEHICLE_AREA_TYPE_GLOBAL
        }
    }

    /**
     * 第一排左侧车门
     */
    data object DoorRow1Left : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaDoor.DOOR_ROW_1_LEFT
        }
    }

    /**
     * 第一排右侧车门
     */
    data object DoorRow1Right : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaDoor.DOOR_ROW_1_RIGHT
        }
    }

    /**
     * 第二排左侧车门
     */
    data object DoorRow2Left : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaDoor.DOOR_ROW_2_LEFT
        }
    }

    /**
     * 第二排右侧车门
     */
    data object DoorRow2Right : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaDoor.DOOR_ROW_2_RIGHT
        }
    }

    /**
     * 尾门
     */
    data object DoorRear : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaDoor.DOOR_REAR
        }
    }

    /**
     * 第一排左侧车窗
     */
    data object WindowRow1Left : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaWindow.WINDOW_ROW_1_LEFT
        }
    }

    /**
     * 第一排右侧车窗
     */
    data object WindowRow1Right : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaWindow.WINDOW_ROW_1_RIGHT
        }
    }

    /**
     * 第二排左侧车窗
     */
    data object WindowRow2Left : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaWindow.WINDOW_ROW_2_LEFT
        }
    }

    /**
     * 第二排右侧车窗
     */
    data object WindowRow2Right : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaWindow.WINDOW_ROW_2_RIGHT
        }
    }

    /**
     * 第一排左侧座椅
     */
    data object SeatRow1Left : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaSeat.SEAT_ROW_1_LEFT
        }
    }

    /**
     * 第一排右侧座椅
     */
    data object SeatRow1Right : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaSeat.SEAT_ROW_1_RIGHT
        }
    }

    /**
     * 第二排左侧座椅
     */
    data object SeatRow2Left : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaSeat.SEAT_ROW_2_LEFT
        }
    }

    /**
     * 第二排右侧座椅
     */
    data object SeatRow2Right : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaSeat.SEAT_ROW_2_RIGHT
        }
    }

    /**
     * 第三排左侧座椅
     */
    data object SeatRow3Left : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaSeat.SEAT_ROW_3_LEFT
        }
    }

    /**
     * 第三排右侧座椅
     */
    data object SeatRow3Right : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaSeat.SEAT_ROW_3_RIGHT
        }
    }

    /**
     * 前雨刮
     */
    data object WindowFrontWindshield : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaWindow.WINDOW_FRONT_WINDSHIELD
        }
    }

    /**
     * 后雨刮
     */
    data object WindowRearWindshield : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaWindow.WINDOW_REAR_WINDSHIELD
        }
    }

    /**
     * 前遮阳帘
     */
    data object WindowRoofTop1 : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaWindow.WINDOW_ROOF_TOP_1
        }
    }

    /**
     * 后遮阳帘
     */
    data object WindowRoofTop2 : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaWindow.WINDOW_ROOF_TOP_2
        }
    }

    /**
     * 左后视镜
     */
    data object MirrorDriverLeft : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaMirror.MIRROR_DRIVER_LEFT
        }
    }

    /**
     * 右后视镜
     */
    data object MirrorDriverRight : CarVehicleArea() {
        override fun toCarPropertyAreaId(): Int {
            return VehicleAreaMirror.MIRROR_DRIVER_RIGHT
        }
    }

    abstract fun toCarPropertyAreaId(): Int

    fun matchAreaId(areaId: Int): Boolean {
        return toCarPropertyAreaId() == areaId
    }

}

package cn.iocoder.yudao.module.takeout.service.deliveryslot;

import java.time.LocalDate;

public record DeliverySlot(LocalDate expectedDate, int timeSlot) {
}

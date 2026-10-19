package cn.iocoder.yudao.module.takeout.service.holiday;

import java.time.LocalDate;

/**
 * 法定节假日 / 调休日历。周日默认不可点餐；调休上班日可点。
 */
public interface HolidayService {

    /**
     * @return true 表示该日不可作为点餐日或送餐日（周日或法定节假日）
     */
    boolean isClosedDay(LocalDate date);

}

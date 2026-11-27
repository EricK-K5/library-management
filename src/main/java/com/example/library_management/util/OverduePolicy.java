package com.example.library_management.util;

import com.example.library_management.entity.BorrowRecord;
import com.example.library_management.enums.BorrowStatus;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class OverduePolicy {

    private OverduePolicy() {
    }

    // Số ngày quá hạn; ngày đến hạn vẫn được xem là hợp lệ.
    public static long lateDays(LocalDate dueDate, LocalDate today) {
        if (dueDate == null || today == null) {
            return 0;
        }

        return Math.max(0, ChronoUnit.DAYS.between(dueDate, today));
    }

    // Chỉ tính ngày quá hạn khi bản ghi vẫn đang giữ sách.
    public static long overdueDays(BorrowRecord record) {
        if (record == null || record.getDueDate() == null || record.getStatus() == null) {
            return 0;
        }

        return switch (record.getStatus()) {
            case BORROWED, OVERDUE -> lateDays(record.getDueDate(), LocalDate.now());
            case LOST -> record.getLostDate() != null
                    ? lateDays(record.getDueDate(), record.getLostDate())
                    : 0;
            case RETURNED -> record.getReturnDate() != null
                    ? lateDays(record.getDueDate(), record.getReturnDate())
                    : 0;
        };
    }
}
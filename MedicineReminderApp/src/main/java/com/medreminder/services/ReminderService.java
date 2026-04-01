package com.medreminder.services;

import com.medreminder.dao.ReminderDao;
import com.medreminder.entities.Medicine;
import com.medreminder.entities.Reminder;
import com.medreminder.entities.ReminderStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class ReminderService {

    private final ReminderDao reminderDao;

    public ReminderService() {
        this.reminderDao = new ReminderDao();
    }

    public void generateRemindersForMedicine(Medicine medicine, List<LocalTime> times) {
        LocalDate currentDate = medicine.getStartDate();
        LocalDate endDate = medicine.getEndDate();

        while (!currentDate.isAfter(endDate)) {
            for (LocalTime time : times) {
                LocalDateTime reminderDateTime = LocalDateTime.of(currentDate, time);
                Reminder reminder = new Reminder(reminderDateTime, ReminderStatus.PENDING);
                
                // Add correctly via Medicine entity structure mapping
                medicine.addReminder(reminder); 
                
                // (Note: In pure JPA with proper cascade saving, adding to medicine and saving medicine usually saves reminders, 
                // but since we are doing this dynamically, we can also manually invoke save.)
                reminderDao.save(reminder);
            }
            currentDate = currentDate.plusDays(1);
        }
    }

    public List<Reminder> getUpcomingReminders(Long userId) {
        // Simple logic to fetch all reminders. Could be filtered for future only natively.
        return reminderDao.findByUserId(userId);
    }

    public void markReminderTaken(Long reminderId) {
        Reminder reminder = reminderDao.findById(reminderId);
        if (reminder != null) {
            reminder.setStatus(ReminderStatus.TAKEN);
            reminderDao.update(reminder);
        }
    }

    public void markReminderSkipped(Long reminderId) {
        Reminder reminder = reminderDao.findById(reminderId);
        if (reminder != null) {
            reminder.setStatus(ReminderStatus.SKIPPED);
            reminderDao.update(reminder);
        }
    }
}

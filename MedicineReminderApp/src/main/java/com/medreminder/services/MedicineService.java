package com.medreminder.services;

import com.medreminder.dao.MedicineDao;
import com.medreminder.entities.Medicine;
import com.medreminder.entities.User;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class MedicineService {

    private final MedicineDao medicineDao;
    private final ReminderService reminderService;

    public MedicineService() {
        this.medicineDao = new MedicineDao();
        this.reminderService = new ReminderService();
    }

    public Medicine addMedicine(User user, String name, String dosage, LocalDate startDate, LocalDate endDate, List<LocalTime> reminderTimes) {
        Medicine medicine = new Medicine(name, dosage, startDate, endDate);
        medicine.setUser(user);

        // Save medicine first to get its generated ID
        medicineDao.save(medicine);

        // Generate reminders using the ReminderService helper
        reminderService.generateRemindersForMedicine(medicine, reminderTimes);

        return medicine;
    }

    public List<Medicine> getUserMedicines(Long userId) {
        return medicineDao.findByUserId(userId);
    }

    public void deleteMedicine(Long medicineId) {
        Medicine medicine = medicineDao.findById(medicineId);
        if(medicine != null) {
            medicineDao.delete(medicine);
            System.out.println("Medicine deleted successfully.");
        } else {
            System.out.println("Medicine not found.");
        }
    }
}

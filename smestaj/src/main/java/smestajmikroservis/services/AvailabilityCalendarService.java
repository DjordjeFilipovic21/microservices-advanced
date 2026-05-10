package smestajmikroservis.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import smestajmikroservis.dtos.AvailabilityCalendarDto;
import smestajmikroservis.entity.AvailabilityCalendar;
import smestajmikroservis.entity.Unit;
import smestajmikroservis.repository.AvailabilityCalendarRepository;
import smestajmikroservis.repository.UnitRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class AvailabilityCalendarService {

    @Autowired
    private AvailabilityCalendarRepository availabilityCalendarRepository;
    @Autowired
    private UnitRepository unitRepository;

    public AvailabilityCalendarDto addReservation(AvailabilityCalendarDto availabilityCalendarDto) {
        AvailabilityCalendar availabilityCalendar = new AvailabilityCalendar();
        Unit unit = unitRepository.findByNameAndType(availabilityCalendarDto.getUnitName(), availabilityCalendarDto.getUnitType());
        if(unit == null) {
            throw new IllegalArgumentException("Unit not found");
        }
        if(jeZauzeto(availabilityCalendarDto)) //2. provera
            throw new IllegalArgumentException("Jedinica je vec zauzeta");


        availabilityCalendar.setUnit(unit);
        availabilityCalendar.setReason(availabilityCalendarDto.getReason());
        availabilityCalendar.setStartDate(availabilityCalendarDto.getStartDate());
        availabilityCalendar.setEndDate(availabilityCalendarDto.getEndDate());

        availabilityCalendarRepository.save(availabilityCalendar);

        return availabilityCalendarDto;
    }

    public boolean jeZauzeto(AvailabilityCalendarDto availabilityCalendarDto){

        String unitName = availabilityCalendarDto.getUnitName();
        LocalDate startDate = availabilityCalendarDto.getStartDate();

        LocalDate endDate = availabilityCalendarDto.getEndDate();
        Unit unit = unitRepository.findByNameAndType(unitName, availabilityCalendarDto.getUnitType());
        if(unit == null) {
            throw new IllegalArgumentException("Unit not found");
        }
        String unitAddress = unit.getAddress().getStreetAddress();
        List<AvailabilityCalendar> lista = new ArrayList<AvailabilityCalendar>();
                lista.addAll(availabilityCalendarRepository.findOccupiedByDateAndUnitNameAndAddress(startDate,endDate,unitName,unitAddress));
        return !lista.isEmpty();
    }
}

package com.udacity.jdnd.course3.critter.schedule;

import com.udacity.jdnd.course3.critter.pet.Pet;
import com.udacity.jdnd.course3.critter.pet.PetRepository;
import com.udacity.jdnd.course3.critter.user.Customer;
import com.udacity.jdnd.course3.critter.user.CustomerRepository;
import com.udacity.jdnd.course3.critter.user.Employee;
import com.udacity.jdnd.course3.critter.user.EmployeeRepository;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ScheduleService {

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private CustomerRepository customerRepository;

    public Schedule saveSchedule(Schedule schedule, List<Long> employeeIds, List<Long> petIds) {
        List<Employee> employees = employeeIds.stream()
                .map(this::loadEmployeeById)
                .collect(Collectors.toList());

        List<Pet> pets = petIds.stream()
                .map(this::loadPetById)
                .collect(Collectors.toList());

        schedule.setEmployees(employees);
        schedule.setPets(pets);

        return scheduleRepository.save(schedule);
    }

    private Employee loadEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No employee exists with id=" + id));
    }

    private Pet loadPetById(Long id) {
        return petRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No pet exists with id=" + id));
    }

    /**
     * Ensure that lazily loaded collections on the schedule are initialized while
     * still inside the transactional boundary.
     */
    private void ensureAssociationsLoaded(Schedule schedule) {
        if (schedule.getEmployees() != null) {
            Hibernate.initialize(schedule.getEmployees());
        }
        if (schedule.getPets() != null) {
            Hibernate.initialize(schedule.getPets());
        }
    }

    public List<Schedule> getAllSchedules() {
        List<Schedule> schedules = scheduleRepository.findAll();
        schedules.forEach(this::ensureAssociationsLoaded);
        return schedules;
    }

    public List<Schedule> getScheduleForEmployee(long employeeId) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("No employee exists with id=" + employeeId));
        List<Schedule> schedules = scheduleRepository.findByEmployeesContaining(employee);
        schedules.forEach(this::ensureAssociationsLoaded);
        return schedules;
    }

    public List<Schedule> getScheduleForPet(long petId) {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new IllegalArgumentException("No pet exists with id=" + petId));
        List<Schedule> schedules = scheduleRepository.findByPetsContaining(pet);
        schedules.forEach(this::ensureAssociationsLoaded);
        return schedules;
    }

    public List<Schedule> getScheduleForCustomer(long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("No customer exists with id=" + customerId));
        List<Schedule> schedules = scheduleRepository.findByPetsOwner(customer);
        schedules.forEach(this::ensureAssociationsLoaded);
        return schedules;
    }
}

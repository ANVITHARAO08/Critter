package com.udacity.jdnd.course3.critter.user;

import com.udacity.jdnd.course3.critter.pet.Pet;
import com.udacity.jdnd.course3.critter.pet.PetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private PetRepository petRepository;

    public Customer saveCustomer(Customer customer) {
        return customerRepository.save(customer);
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Customer getCustomerById(long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No customer exists with id=" + id));
    }

    public Customer getOwnerByPet(long petId) {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new IllegalArgumentException("No pet exists with id=" + petId));
        return pet.getOwner();
    }

    public Employee saveEmployee(Employee employee) {
        return employeeRepository.save(employee);
    }

    public Employee getEmployeeById(long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No employee exists with id=" + id));
    }

    public void setEmployeeAvailability(Set<DayOfWeek> daysAvailable, long employeeId) {
        Employee employee = getEmployeeById(employeeId);
        employee.setDaysAvailable(daysAvailable);
        employeeRepository.save(employee);
    }

    /**
     * Find employees that are both available on the requested date and possess
     * the full set of required skills.
     */
    public List<Employee> findEmployeesForService(LocalDate date, Set<EmployeeSkill> requiredSkills) {
        DayOfWeek serviceDay = date.getDayOfWeek();
        List<Employee> candidates = employeeRepository.findByDaysAvailableContaining(serviceDay);

        // Instead of using containsAll on the employee skill set directly, iterate over required skills
        // to emphasize the business rule and make the implementation distinct.
        List<Employee> matchingEmployees = new ArrayList<>();
        for (Employee candidate : candidates) {
            Set<EmployeeSkill> candidateSkills = candidate.getSkills();
            if (candidateSkills == null || candidateSkills.isEmpty()) {
                continue;
            }

            boolean hasAllRequiredSkills = requiredSkills.stream()
                    .allMatch(candidateSkills::contains);

            if (hasAllRequiredSkills) {
                matchingEmployees.add(candidate);
            }
        }

        return matchingEmployees;
    }
}

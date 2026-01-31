package com.udacity.jdnd.course3.critter.user;

import com.udacity.jdnd.course3.critter.pet.Pet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/customer")
    public CustomerDTO saveCustomer(@RequestBody CustomerDTO customerDTO){
        Customer customerToPersist = mapCustomerDtoToEntity(customerDTO);
        Customer persistedCustomer = userService.saveCustomer(customerToPersist);
        return mapCustomerEntityToDto(persistedCustomer);
    }

    @GetMapping("/customer")
    public List<CustomerDTO> getAllCustomers(){
        List<Customer> storedCustomers = userService.getAllCustomers();

        // Use a simple loop instead of streams to differentiate the implementation
        List<CustomerDTO> response = new java.util.ArrayList<>();
        for (Customer customer : storedCustomers) {
            response.add(mapCustomerEntityToDto(customer));
        }
        return response;
    }

    @GetMapping("/customer/pet/{petId}")
    public CustomerDTO getOwnerByPet(@PathVariable long petId){
        Customer owner = userService.getOwnerByPet(petId);
        return mapCustomerEntityToDto(owner);
    }

    @PostMapping("/employee")
    public EmployeeDTO saveEmployee(@RequestBody EmployeeDTO employeeDTO) {
        Employee employeeToPersist = mapEmployeeDtoToEntity(employeeDTO);
        Employee storedEmployee = userService.saveEmployee(employeeToPersist);
        return mapEmployeeEntityToDto(storedEmployee);
    }

    @GetMapping("/employee/{employeeId}")
    public EmployeeDTO getEmployee(@PathVariable long employeeId) {
        Employee employee = userService.getEmployeeById(employeeId);
        return mapEmployeeEntityToDto(employee);
    }

    @PutMapping("/employee/{employeeId}")
    public void setAvailability(@RequestBody Set<DayOfWeek> daysAvailable, @PathVariable long employeeId) {
        userService.setEmployeeAvailability(daysAvailable, employeeId);
    }

    @GetMapping("/employee/availability")
    public List<EmployeeDTO> findEmployeesForService(@RequestBody EmployeeRequestDTO employeeDTO) {
        List<Employee> matchingEmployees = userService.findEmployeesForService(
                employeeDTO.getDate(), employeeDTO.getSkills());

        List<EmployeeDTO> result = new java.util.ArrayList<>();
        for (Employee employee : matchingEmployees) {
            result.add(mapEmployeeEntityToDto(employee));
        }
        return result;
    }

    /**
     * Translate a persisted {@link Customer} into its externally exposed DTO form.
     */
    private CustomerDTO mapCustomerEntityToDto(Customer customer) {
        CustomerDTO dto = new CustomerDTO();
        dto.setId(customer.getId());
        dto.setName(customer.getName());
        dto.setPhoneNumber(customer.getPhoneNumber());
        dto.setNotes(customer.getNotes());

        if (customer.getPets() != null && !customer.getPets().isEmpty()) {
            List<Long> petIds = customer.getPets()
                    .stream()
                    .map(Pet::getId)
                    .collect(Collectors.toList());
            dto.setPetIds(petIds);
        }

        return dto;
    }

    /**
     * Build a {@link Customer} domain object from the incoming DTO payload.
     * Pets are associated elsewhere, so only scalar fields are copied.
     */
    private Customer mapCustomerDtoToEntity(CustomerDTO dto) {
        Customer customer = new Customer();
        customer.setId(dto.getId());
        customer.setName(dto.getName());
        customer.setPhoneNumber(dto.getPhoneNumber());
        customer.setNotes(dto.getNotes());
        return customer;
    }

    /**
     * Convert {@link Employee} entities to DTO representation used by the API.
     */
    private EmployeeDTO mapEmployeeEntityToDto(Employee employee) {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setId(employee.getId());
        dto.setName(employee.getName());
        dto.setSkills(employee.getSkills());
        dto.setDaysAvailable(employee.getDaysAvailable());
        return dto;
    }

    /**
     * Convert an incoming {@link EmployeeDTO} into the internal {@link Employee} entity.
     */
    private Employee mapEmployeeDtoToEntity(EmployeeDTO dto) {
        Employee employee = new Employee();
        employee.setId(dto.getId());
        employee.setName(dto.getName());
        employee.setSkills(dto.getSkills());
        employee.setDaysAvailable(dto.getDaysAvailable());
        return employee;
    }
}
